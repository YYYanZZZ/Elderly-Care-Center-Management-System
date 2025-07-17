<!--
 * @Description: 园区3D展示组件
 * @Author: Jay-x13 
 * @Date: 2025-06-15
-->
<template>
  <div class="park-container">
    <!-- 加载进度条 -->
    <div id="loading-container" v-if="loading">
      <div class="loading-text">正在加载模型：{{ loadingProgress }}%</div>
      <div class="loading-bar">
        <div class="loading-progress" :style="{ width: loadingProgress + '%' }"></div>
      </div>
    </div>
    
    <!-- 操作按钮 -->
    <div class="control-panel">
      <el-button type="primary" @click="resetView">重置视角</el-button>
      <el-button type="primary" @click="toggleDayNight">{{ isDay ? '夜间模式' : '白天模式' }}</el-button>
    </div>

    <!-- 3D场景容器 -->
    <div ref="containerRef" class="scene-container"></div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as THREE from 'three'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls'
import { GLTFLoader } from 'three/examples/jsm/loaders/GLTFLoader'
import { Water } from 'three/examples/jsm/objects/Water2'
import { Sky } from 'three/examples/jsm/objects/Sky'
import { DRACOLoader } from 'three/examples/jsm/loaders/DRACOLoader.js'

// 状态变量
const containerRef = ref<HTMLElement | null>(null)
const loading = ref(true)
const loadingProgress = ref(0)
const isDay = ref(true)

// Three.js 相关变量
let scene: THREE.Scene
let camera: THREE.PerspectiveCamera
let renderer: THREE.WebGLRenderer
let controls: OrbitControls
let sky: Sky
let water: Water
let animationFrameId: number
let isUnmounted = false // 防止动画死循环
let carModel: any = null;
let carProgress = 0;
const carVelocity = 0.001;
const carCurve = new THREE.CatmullRomCurve3([
  new THREE.Vector3(11.5, 0, 18),
  new THREE.Vector3(11.5, 0, 34),
  new THREE.Vector3(35, 0, 34),
  new THREE.Vector3(35, 0, 31),
  new THREE.Vector3(11.5, 0, 31)
]);
carCurve.curveType = 'catmullrom';
carCurve.closed = true;

// 模型组
const models = {
  office: null as THREE.Group | null,
  laboratory: null as THREE.Group | null,
  trees: null as THREE.Group | null,
  lamps: null as THREE.Group | null,
  people: null as THREE.Group | null,
  billboard: null as THREE.Group | null,
  swimmingPool: null as THREE.Group | null,
  car: null as THREE.Group | null
}

const dracoKeys = ['office', 'city', 'billboard', 'swimmingPool']; // 需要 DRACOLoader 的模型key

// 初始化场景
const initScene = () => {
  if (!containerRef.value) return

  // 创建场景
  scene = new THREE.Scene()
  
  // 创建相机
  const width = containerRef.value.clientWidth
  const height = containerRef.value.clientHeight
  camera = new THREE.PerspectiveCamera(45, width / height, 0.1, 1000)
  camera.position.set(17, 10, 52)
  camera.lookAt(0, 0, 0)

  // 创建渲染器
  renderer = new THREE.WebGLRenderer({ antialias: true })
  renderer.setSize(width, height)
  renderer.setPixelRatio(window.devicePixelRatio)
  renderer.shadowMap.enabled = true
  renderer.shadowMap.type = THREE.PCFSoftShadowMap
  containerRef.value.appendChild(renderer.domElement)

  // 添加轨道控制器
  controls = new OrbitControls(camera, renderer.domElement)
  controls.enableDamping = true
  controls.dampingFactor = 0.05
  controls.maxPolarAngle = Math.PI / 2.1 // 限制上下视角

  // 初始化天空盒
  initSkybox()
  
  // 初始化光照
  initLights()
  
  // 初始化水面
  initWater()
  
  // 加载所有模型
  loadAllModels()
}

// 初始化天空盒
const initSkybox = () => {
  sky = new Sky()
  sky.scale.setScalar(10000)
  scene.add(sky)

  const skyUniforms = sky.material.uniforms
  skyUniforms['turbidity'].value = 10
  skyUniforms['rayleigh'].value = 2
  skyUniforms['mieCoefficient'].value = 0.005
  skyUniforms['mieDirectionalG'].value = 0.8

  const parameters = {
    elevation: 2,
    azimuth: 180
  }

  const phi = THREE.MathUtils.degToRad(90 - parameters.elevation)
  const theta = THREE.MathUtils.degToRad(parameters.azimuth)
  const sunPosition = new THREE.Vector3()
  sunPosition.setFromSphericalCoords(1, phi, theta)
  skyUniforms['sunPosition'].value.copy(sunPosition)
}

// 初始化光照
const initLights = () => {
  // 环境光
  const ambientLight = new THREE.AmbientLight(0xffffff, 1)
  ambientLight.name = 'AmbientLight'
  scene.add(ambientLight)

  // 平行光（太阳光）
  const directionalLight = new THREE.DirectionalLight(0xffffff, 3)
  directionalLight.position.set(100, 100, -10)
  directionalLight.castShadow = true
  scene.add(directionalLight)

  // 聚光灯组（夜间照明）
  const spotLights = new THREE.Group()
  spotLights.name = 'SpotLights'
  const positions = [
    [10, 32, -30],
    [-2.5, 32, -30],
    [-15, 32, -30],
    [22.5, 32, -30]
  ]
  
  positions.forEach(pos => {
    const spotLight = new THREE.SpotLight(0xffffff, 1)
    spotLight.position.set(pos[0], pos[1], pos[2])
    spotLight.target.position.set(pos[0], pos[1] - 2, pos[2] - 1)
    spotLight.visible = false
    spotLights.add(spotLight)
    spotLights.add(spotLight.target)
  })
  
  scene.add(spotLights)
}

// 初始化水面
const initWater = () => {
  const waterGeometry = new THREE.PlaneGeometry(10000, 10000)
  water = new Water(waterGeometry, {
    textureWidth: 512,
    textureHeight: 512,
    waterNormals: new THREE.TextureLoader().load('/textures/waternormals.jpg', function (texture) {
      texture.wrapS = texture.wrapT = THREE.RepeatWrapping
    }),
    sunDirection: new THREE.Vector3(0, 1, 0),
    sunColor: 0xffffff,
    waterColor: 0x001e0f,
    distortionScale: 3.7,
    fog: scene.fog !== undefined
  })
  water.rotation.x = -Math.PI / 2
  water.position.y = -2
  scene.add(water)
}

// 加载所有模型
const loadAllModels = async () => {
  const modelPaths: Record<string, string> = {
    office: '/models/office.glb',
    laboratory: '/models/laboratoryBuild.gltf',
    city: '/models/city-v1.glb',
    lamps: '/models/lightpostDouble.glb',
    swimmingPool: '/models/pool.glb',
    car: '/models/car13.gltf'
  }
  let loadedCount = 0
  const totalModels = Object.keys(modelPaths).length
  for (const [key, path] of Object.entries(modelPaths)) {
    if (isUnmounted) break
    try {
      const loader = new GLTFLoader()
      let dracoLoader: DRACOLoader | null = null
      if (dracoKeys.includes(key)) {
        dracoLoader = new DRACOLoader()
        dracoLoader.setDecoderPath('/draco/')
        dracoLoader.setDecoderConfig({ type: 'js' })
        loader.setDRACOLoader(dracoLoader)
      }
      const gltf = await new Promise<any>((resolve, reject) => {
        loader.load(
          path,
          (gltf) => resolve(gltf),
          (progress) => {
            if (progress && 'lengthComputable' in progress && progress.lengthComputable) {
              const percent = (progress.loaded / progress.total) * 100
              loadingProgress.value = Math.floor((loadedCount * 100 + percent) / totalModels)
            }
          },
          (error) => reject(error)
        )
      })
      if (dracoLoader) dracoLoader.dispose()
      if (!gltf.scene) throw new Error('无效模型')
      const model = gltf.scene
      model.traverse((child: any) => {
        if (child.isMesh) {
          child.castShadow = true
          child.receiveShadow = true
        }
      })
      switch(key) {
        case 'office':
          model.rotation.y = Math.PI;
          model.position.set(16, 0, -5);
          model.scale.set(0.2, 0.2, 0.2);
          break;
        case 'laboratory':
          model.rotation.y = Math.PI / 2;
          model.position.set(-17, 0, 5);
          model.scale.set(0.7, 0.7, 0.7);
          break;
        case 'city':
          model.position.set(0, 0, 0);
          break;
        case 'lamps':
          model.position.set(0, 0, 20);
          break;
        case 'swimmingPool':
          model.position.set(12, 1, -16);
          model.scale.set(0.6, 0.5, 0.6);
          break;
        case 'car':
          model.position.set(11.5, 0, 18);
          model.scale.set(1, 1, 1);
          model.name = '快递车';
          carModel = model;
          break;
      }
      if (key !== 'people') {
        models[key as keyof typeof models] = model
        scene.add(model)
      }
      loadedCount++
    } catch (error) {
      console.error(`加载模型 ${key} 失败:`, error)
    }
  }
  loading.value = false
}

// 切换日夜模式
const toggleDayNight = () => {
  isDay.value = !isDay.value
  
  const ambientLight = scene.getObjectByName('AmbientLight') as THREE.AmbientLight
  const directionalLight = scene.getObjectByProperty('type', 'DirectionalLight') as THREE.DirectionalLight
  const spotLights = scene.getObjectsByProperty('type', 'SpotLight') as THREE.SpotLight[]
  
  if (isDay.value) {
    // 切换到白天模式
    ambientLight.intensity = 1
    directionalLight.visible = true
    spotLights.forEach(light => light.visible = false)
    sky.material.uniforms['sunPosition'].value.y = 1
  } else {
    // 切换到夜间模式
    ambientLight.intensity = 0.3
    directionalLight.visible = false
    spotLights.forEach(light => light.visible = true)
    sky.material.uniforms['sunPosition'].value.y = -1
  }
}

// 重置视角
const resetView = () => {
  camera.position.set(17, 10, 52)
  camera.lookAt(0, 0, 0)
  controls.reset()
}

// 动画循环加防护
const animate = () => {
  if (isUnmounted || !scene || !camera || !renderer) return
  animationFrameId = requestAnimationFrame(animate)
  if (water && water.material && water.material.uniforms && water.material.uniforms['time']) {
    water.material.uniforms['time'].value += 1.0 / 60.0
  }
  // 小车轨迹动画
  if (carModel) {
    const point = carCurve.getPointAt(carProgress);
    const pointBox = carCurve.getPointAt((carProgress + carVelocity) % 1);
    carModel.position.set(point.x, point.y, point.z);
    carModel.lookAt(pointBox.x, pointBox.y, pointBox.z);
    carProgress += carVelocity;
    if (carProgress > 1) carProgress = 0;
  }
  controls && controls.update()
  renderer.render(scene, camera)
}

// 处理窗口大小变化
const handleResize = () => {
  if (!containerRef.value || !camera || !renderer) return
  const width = containerRef.value.clientWidth
  const height = containerRef.value.clientHeight
  camera.aspect = width / height
  camera.updateProjectionMatrix()
  renderer.setSize(width, height)
}

onMounted(() => {
  isUnmounted = false
  initScene()
  animate()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  isUnmounted = true
  window.removeEventListener('resize', handleResize)
  cancelAnimationFrame(animationFrameId)
  // 彻底清理 Three.js 资源
  if (scene) scene.clear()
  if (renderer) renderer.dispose()
  // 置空对象，防止 animate 继续访问
  // @ts-ignore
  scene = null; camera = null; renderer = null; controls = null; sky = null; water = null;
})
</script>

<style scoped>
.park-container {
  width: 100%;
  height: 100vh;
  position: relative;
  overflow: hidden;
}

.scene-container {
  width: 100%;
  height: 100%;
}

.control-panel {
  position: absolute;
  top: 20px;
  right: 20px;
  z-index: 100;
  display: flex;
  gap: 10px;
}

#loading-container {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  z-index: 1000;
  background: rgba(0, 0, 0, 0.7);
  padding: 20px;
  border-radius: 8px;
  color: white;
  text-align: center;
}

.loading-text {
  margin-bottom: 10px;
}

.loading-bar {
  width: 200px;
  height: 10px;
  background: #333;
  border-radius: 5px;
  overflow: hidden;
}

.loading-progress {
  height: 100%;
  background: #4CAF50;
  transition: width 0.3s ease;
}
</style> 