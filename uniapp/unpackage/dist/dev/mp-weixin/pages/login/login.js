"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const common_assets = require("../../common/assets.js");
const uniIcons = () => "../../node-modules/@dcloudio/uni-ui/lib/uni-icons/uni-icons.js";
const _sfc_main = {
  components: { uniIcons },
  data() {
    return {
      loginName: "",
      password: "",
      errorMsg: "",
      showPassword: false
    };
  },
  methods: {
    togglePassword() {
      this.showPassword = !this.showPassword;
    },
    async handleLogin() {
      this.errorMsg = "";
      if (!this.loginName || !this.password) {
        this.errorMsg = "请输入用户名和密码";
        return;
      }
      try {
        const [err, res] = await utils_api.loginApi({
          loginName: this.loginName,
          password: this.password,
          role: 2
        });
        if (err) {
          this.errorMsg = "网络异常，请检查网络连接";
          return;
        }
        if (res && res.data) {
          if (res.data.code === 200) {
            common_vendor.index.setStorageSync("token", res.data.result.token);
            common_vendor.index.showToast({ title: "登录成功" });
            common_vendor.index.switchTab({ url: "/pages/message/index" });
          } else if (res.data.code === 401 || res.data.code === 400) {
            this.errorMsg = "用户名或密码错误，请重新输入";
          } else {
            this.errorMsg = "登录失败，请稍后重试";
          }
        } else {
          this.errorMsg = "服务器无响应，请稍后重试";
        }
      } catch (e) {
        this.errorMsg = "请求异常，请稍后重试";
      }
    }
  }
};
if (!Array) {
  const _component_uniIcons = common_vendor.resolveComponent("uniIcons");
  const _component_transition = common_vendor.resolveComponent("transition");
  (_component_uniIcons + _component_transition)();
}
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return common_vendor.e({
    a: common_assets._imports_0,
    b: $data.loginName,
    c: common_vendor.o(($event) => $data.loginName = $event.detail.value),
    d: !$data.showPassword,
    e: $data.password,
    f: common_vendor.o(($event) => $data.password = $event.detail.value),
    g: common_vendor.o($options.togglePassword),
    h: common_vendor.p({
      type: $data.showPassword ? "eye" : "eye-slash",
      size: "22",
      color: "#b0b0b0"
    }),
    i: common_vendor.o((...args) => $options.handleLogin && $options.handleLogin(...args)),
    j: $data.errorMsg
  }, $data.errorMsg ? {
    k: common_vendor.t($data.errorMsg)
  } : {}, {
    l: common_vendor.p({
      name: "fade"
    })
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/login/login.js.map
