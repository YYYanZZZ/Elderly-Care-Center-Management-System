"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = {
  data() {
    const now = common_vendor.dayjs();
    return {
      customerName: "",
      checkoutTypes: ["正常退住", "死亡退住", "保留床位"],
      typeIndex: 0,
      form: {
        id: null,
        customerId: null,
        customerName: "",
        type: "",
        reason: "",
        checkoutDate: now.format("YYYY-MM-DD"),
        checkoutTime: now.format("HH:mm"),
        status: "待审核"
      }
    };
  },
  onLoad(options) {
    this.form.customerId = options.id ? Number(options.id) : null;
    this.customerName = options.name ? decodeURIComponent(options.name) : "";
    this.form.customerName = this.customerName;
  },
  methods: {
    onTypeChange(e) {
      const index = e.detail.value;
      this.typeIndex = index;
      this.form.type = this.checkoutTypes[index];
      common_vendor.index.__f__("log", "at pages/customer/checkoutApply.vue:92", "退住类型变化:", this.form.type);
    },
    onCheckoutDateChange(e) {
      common_vendor.index.__f__("log", "at pages/customer/checkoutApply.vue:95", "退住日期变化:", e.detail.value);
      this.form.checkoutDate = e.detail.value;
    },
    onCheckoutTimeChange(e) {
      common_vendor.index.__f__("log", "at pages/customer/checkoutApply.vue:99", "退住时间变化:", e.detail.value);
      this.form.checkoutTime = e.detail.value;
    },
    async submitForm() {
      var _a, _b;
      if (!this.form.type) {
        common_vendor.index.showToast({ title: "请选择退住类型", icon: "none" });
        return;
      }
      if (!this.form.reason) {
        common_vendor.index.showToast({ title: "请输入退住原因", icon: "none" });
        return;
      }
      if (!this.form.checkoutDate || !this.form.checkoutTime) {
        common_vendor.index.showToast({ title: "请选择退住日期和时间", icon: "none" });
        return;
      }
      `${this.form.checkoutDate} ${this.form.checkoutTime}:00`;
      const submitData = {
        id: null,
        customerId: this.form.customerId,
        caregiverId: null,
        outType: this.form.type,
        reason: this.form.reason,
        applyTime: common_vendor.dayjs().toISOString(),
        approveStatus: "待审核",
        approveUserId: null,
        approveTime: null,
        remark: ""
      };
      common_vendor.index.__f__("log", "at pages/customer/checkoutApply.vue:128", "提交退住申请数据:", submitData);
      try {
        const token = common_vendor.index.getStorageSync("token");
        if (!token) {
          common_vendor.index.showToast({ title: "请先登录", icon: "none" });
          return;
        }
        common_vendor.index.showLoading({ title: "提交中..." });
        const res = await new Promise((resolve, reject) => {
          common_vendor.index.request({
            url: "http://localhost:7000/customerservice/check-out-apply",
            method: "POST",
            data: submitData,
            header: {
              "Content-Type": "application/json",
              token
            },
            success: resolve,
            fail: reject
          });
        });
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("log", "at pages/customer/checkoutApply.vue:154", "API响应:", res);
        if (res.statusCode === 200 && res.data && res.data.code === 200) {
          common_vendor.index.showToast({ title: "退住申请提交成功", icon: "success" });
          setTimeout(() => {
            common_vendor.index.navigateBack();
          }, 800);
        } else {
          const errorMsg = ((_a = res.data) == null ? void 0 : _a.msg) || ((_b = res.data) == null ? void 0 : _b.message) || "提交失败";
          common_vendor.index.showToast({ title: errorMsg, icon: "none" });
        }
      } catch (error) {
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("error", "at pages/customer/checkoutApply.vue:167", "提交退住申请失败:", error);
        common_vendor.index.showToast({ title: "网络错误，请重试", icon: "none" });
      }
    },
    goBack() {
      common_vendor.index.navigateBack();
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return {
    a: common_vendor.t($data.customerName),
    b: common_vendor.t($data.form.type || "选择退住类型"),
    c: $data.checkoutTypes,
    d: $data.typeIndex,
    e: common_vendor.o((...args) => $options.onTypeChange && $options.onTypeChange(...args)),
    f: $data.form.reason,
    g: common_vendor.o(($event) => $data.form.reason = $event.detail.value),
    h: common_vendor.t($data.form.checkoutDate || "选择退住日期"),
    i: $data.form.checkoutDate,
    j: common_vendor.o((...args) => $options.onCheckoutDateChange && $options.onCheckoutDateChange(...args)),
    k: common_vendor.t($data.form.checkoutTime || "选择退住时间"),
    l: $data.form.checkoutTime,
    m: common_vendor.o((...args) => $options.onCheckoutTimeChange && $options.onCheckoutTimeChange(...args)),
    n: common_vendor.o((...args) => $options.submitForm && $options.submitForm(...args)),
    o: common_vendor.o((...args) => $options.goBack && $options.goBack(...args))
  };
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/customer/checkoutApply.js.map
