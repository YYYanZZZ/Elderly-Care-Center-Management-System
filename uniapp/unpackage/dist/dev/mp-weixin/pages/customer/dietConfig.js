"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = {
  data() {
    return {
      customerId: "",
      customerName: "",
      dietCycle: null,
      specialNeed: "",
      loading: false,
      saving: false
    };
  },
  onLoad(options) {
    this.customerId = options.id;
    this.customerName = options.name ? decodeURIComponent(options.name) : "";
    this.fetchDietCycle();
    this.fetchSpecialNeed();
  },
  methods: {
    async fetchDietCycle() {
      this.loading = true;
      try {
        common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:64", "获取膳食周期信息，客户:", this.customerName);
        const token = common_vendor.index.getStorageSync("token");
        if (!token) {
          common_vendor.index.__f__("error", "at pages/customer/dietConfig.vue:68", "Token不存在，请重新登录");
          common_vendor.index.showToast({ title: "请重新登录", icon: "none" });
          return;
        }
        const res = await new Promise((resolve, reject) => {
          common_vendor.index.request({
            url: "http://localhost:2000/foodservice/caregiver-query-customers",
            method: "GET",
            data: {
              page: 1,
              size: 100,
              customerName: this.customerName
            },
            header: { token },
            success: resolve,
            fail: reject
          });
        });
        common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:88", "客户信息接口完整返回:", res.data);
        if (res.data && res.data.code === 200 && res.data.result && Array.isArray(res.data.result.list)) {
          common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:91", "客户列表数据:", res.data.result.list);
          const customerInfo = res.data.result.list.find((item) => {
            const customer = item.customer || {};
            common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:96", "检查客户:", customer.name, "vs", this.customerName, "ID:", customer.id, "vs", this.customerId);
            return customer.id == this.customerId || customer.name === this.customerName;
          });
          common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:100", "找到的客户信息:", customerInfo);
          if (customerInfo) {
            const customer = customerInfo.customer || {};
            common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:104", "客户详细信息:", customer);
            common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:105", "客户信息顶层字段:", customerInfo);
            common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:106", "客户信息所有字段:", Object.keys(customerInfo));
            common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:107", "客户对象所有字段:", Object.keys(customer));
            const cycleId = customer.cycleId || customerInfo.cycleId;
            common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:111", "客户分配的周期ID:", cycleId);
            if (cycleId && (customer.cycleName || customerInfo.cycleName)) {
              const cycleName = customer.cycleName || customerInfo.cycleName || "未知周期";
              const cycleType = customer.cycleType || customerInfo.cycleType || "";
              this.dietCycle = {
                cycleName: cycleType ? `${cycleName}(${cycleType})` : cycleName,
                startDate: "",
                // 暂时不显示起止时间
                endDate: ""
              };
              common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:123", "从客户信息中获取的周期:", this.dietCycle);
            } else {
              this.dietCycle = {
                cycleName: "未分配周期",
                startDate: "",
                endDate: ""
              };
            }
            this.specialNeed = customerInfo.remark || customer.remark || "";
            common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:135", "设置的特殊需求:", this.specialNeed);
          } else {
            common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:138", "未找到匹配的客户信息");
            this.dietCycle = null;
            this.specialNeed = "";
          }
        } else if (res.data && res.data.code === 401) {
          common_vendor.index.__f__("error", "at pages/customer/dietConfig.vue:143", "Token失效，请重新登录");
          common_vendor.index.showToast({ title: "登录已过期，请重新登录", icon: "none" });
          setTimeout(() => {
            common_vendor.index.navigateTo({ url: "/pages/login/login" });
          }, 1500);
        } else {
          common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:149", "客户信息接口返回:", res.data);
          this.dietCycle = null;
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/customer/dietConfig.vue:154", "获取膳食周期失败:", error);
        this.dietCycle = null;
      } finally {
        this.loading = false;
      }
    },
    async fetchCycleDetail(cycleId) {
      try {
        common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:163", "查询周期详情，周期ID:", cycleId);
        const token = common_vendor.index.getStorageSync("token");
        const res = await new Promise((resolve, reject) => {
          common_vendor.index.request({
            url: `http://localhost:2000/foodservice/cycle/list-cycles`,
            method: "GET",
            header: { token },
            success: resolve,
            fail: reject
          });
        });
        common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:176", "周期列表接口返回:", res.data);
        if (res.data && res.data.code === 200 && res.data.result) {
          const cycles = res.data.result;
          const targetCycle = cycles.find((cycle) => cycle.id == cycleId);
          if (targetCycle) {
            this.dietCycle = {
              cycleName: this.dietCycle.cycleName,
              // 保持原有的周期名称
              startDate: targetCycle.startDate || "",
              endDate: targetCycle.endDate || ""
            };
            common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:189", "设置的周期信息:", this.dietCycle);
          } else {
            common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:191", "未找到指定的周期信息");
          }
        } else {
          common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:195", "周期列表查询失败:", res.data);
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/customer/dietConfig.vue:200", "查询周期详情失败:", error);
      }
    },
    async fetchSpecialNeed() {
      try {
        common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:207", "获取特殊需求信息，客户:", this.customerName);
        const token = common_vendor.index.getStorageSync("token");
        if (!token) {
          common_vendor.index.__f__("error", "at pages/customer/dietConfig.vue:211", "Token不存在，请重新登录");
          return;
        }
        const res = await new Promise((resolve, reject) => {
          common_vendor.index.request({
            url: "http://localhost:2000/foodservice/caregiver-query-customers",
            method: "GET",
            data: {
              page: 1,
              size: 100,
              customerName: this.customerName
            },
            header: { token },
            success: resolve,
            fail: reject
          });
        });
        common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:230", "特殊需求接口完整返回:", res.data);
        if (res.data && res.data.code === 200 && res.data.result && Array.isArray(res.data.result.list)) {
          const customerInfo = res.data.result.list.find((item) => {
            const customer = item.customer || {};
            return customer.id == this.customerId || customer.name === this.customerName;
          });
          common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:239", "特殊需求客户信息:", customerInfo);
          if (customerInfo) {
            const customer = customerInfo.customer || {};
            common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:243", "特殊需求详细信息:", {
              customerRemark: customer.remark,
              infoRemark: customerInfo.remark
            });
            this.specialNeed = customerInfo.remark || customer.remark || "";
            common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:249", "设置的特殊需求:", this.specialNeed);
          } else {
            common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:251", "未找到匹配的客户信息");
            this.specialNeed = "";
          }
        } else if (res.data && res.data.code === 401) {
          common_vendor.index.__f__("error", "at pages/customer/dietConfig.vue:255", "Token失效，请重新登录");
          return;
        } else {
          common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:258", "特殊需求接口返回:", res.data);
          this.specialNeed = "";
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/customer/dietConfig.vue:263", "获取特殊需求失败:", error);
        this.specialNeed = "";
      }
    },
    async saveSpecialNeed() {
      var _a;
      if (!this.specialNeed.trim()) {
        common_vendor.index.showToast({ title: "请输入特殊需求", icon: "none" });
        return;
      }
      this.saving = true;
      try {
        common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:276", "保存特殊需求:", this.specialNeed);
        const token = common_vendor.index.getStorageSync("token");
        const res = await new Promise((resolve, reject) => {
          common_vendor.index.request({
            url: "http://localhost:2000/foodservice/update-remark",
            method: "GET",
            data: {
              customerId: this.customerId,
              remark: this.specialNeed.trim()
            },
            header: { token },
            success: resolve,
            fail: reject
          });
        });
        if (res.data && res.data.code === 200) {
          common_vendor.index.showToast({ title: "特殊需求保存成功", icon: "success" });
        } else {
          common_vendor.index.__f__("log", "at pages/customer/dietConfig.vue:296", "保存特殊需求接口返回:", res.data);
          common_vendor.index.showToast({ title: ((_a = res.data) == null ? void 0 : _a.msg) || "保存失败", icon: "none" });
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/customer/dietConfig.vue:301", "保存特殊需求失败:", error);
        common_vendor.index.showToast({ title: "网络错误", icon: "none" });
      } finally {
        this.saving = false;
      }
    },
    formatDate(dateStr) {
      if (!dateStr)
        return "--";
      const date = new Date(dateStr);
      return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, "0")}-${date.getDate().toString().padStart(2, "0")}`;
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return common_vendor.e({
    a: common_vendor.t($data.customerName),
    b: $data.loading
  }, $data.loading ? {} : !$data.dietCycle ? {} : {
    d: common_vendor.t($data.dietCycle.cycleName || "未分配")
  }, {
    c: !$data.dietCycle,
    e: $data.specialNeed,
    f: common_vendor.o(($event) => $data.specialNeed = $event.detail.value),
    g: common_vendor.t($data.specialNeed.length),
    h: common_vendor.t($data.saving ? "保存中..." : "保存特殊需求"),
    i: common_vendor.o((...args) => $options.saveSpecialNeed && $options.saveSpecialNeed(...args)),
    j: $data.saving
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/customer/dietConfig.js.map
