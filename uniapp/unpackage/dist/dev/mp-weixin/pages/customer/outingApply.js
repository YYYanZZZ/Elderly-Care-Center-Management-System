"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = {
  data() {
    const now = common_vendor.dayjs();
    return {
      customerName: "",
      form: {
        id: null,
        customerId: null,
        customerName: "",
        reason: "",
        outingDate: now.format("YYYY-MM-DD"),
        outingTime: now.format("HH:mm"),
        expectedReturnDate: now.format("YYYY-MM-DD"),
        expectedReturnTime: now.add(2, "hour").format("HH:mm"),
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
    onOutingDateChange(e) {
      common_vendor.index.__f__("log", "at pages/customer/outingApply.vue:93", "外出日期变化:", e.detail.value);
      this.form.outingDate = e.detail.value;
    },
    onOutingTimeChange(e) {
      common_vendor.index.__f__("log", "at pages/customer/outingApply.vue:97", "外出时间变化:", e.detail.value);
      this.form.outingTime = e.detail.value;
    },
    onReturnDateChange(e) {
      common_vendor.index.__f__("log", "at pages/customer/outingApply.vue:101", "回院日期变化:", e.detail.value);
      this.form.expectedReturnDate = e.detail.value;
    },
    onReturnTimeChange(e) {
      common_vendor.index.__f__("log", "at pages/customer/outingApply.vue:105", "回院时间变化:", e.detail.value);
      this.form.expectedReturnTime = e.detail.value;
    },
    async submitForm() {
      var _a, _b;
      if (!this.form.reason) {
        common_vendor.index.showToast({ title: "请输入外出事由", icon: "none" });
        return;
      }
      if (!this.form.outingDate || !this.form.outingTime) {
        common_vendor.index.showToast({ title: "请选择外出日期和时间", icon: "none" });
        return;
      }
      if (!this.form.expectedReturnDate || !this.form.expectedReturnTime) {
        common_vendor.index.showToast({ title: "请选择预计回院日期和时间", icon: "none" });
        return;
      }
      const outingTimeFull = `${this.form.outingDate} ${this.form.outingTime}:00`;
      const expectedReturnTimeFull = `${this.form.expectedReturnDate} ${this.form.expectedReturnTime}:00`;
      if (common_vendor.dayjs(expectedReturnTimeFull).isBefore(common_vendor.dayjs(outingTimeFull))) {
        common_vendor.index.showToast({ title: "预计回院时间不能早于外出时间", icon: "none" });
        return;
      }
      const submitData = {
        customerId: this.form.customerId,
        customerName: this.form.customerName,
        reason: this.form.reason,
        outingTime: outingTimeFull,
        expectedReturnTime: expectedReturnTimeFull,
        status: "待审核"
      };
      common_vendor.index.__f__("log", "at pages/customer/outingApply.vue:135", "提交外出申请数据:", submitData);
      try {
        const token = common_vendor.index.getStorageSync("token");
        if (!token) {
          common_vendor.index.showToast({ title: "请先登录", icon: "none" });
          return;
        }
        common_vendor.index.showLoading({ title: "提交中..." });
        const res = await new Promise((resolve, reject) => {
          common_vendor.index.request({
            url: "http://localhost:7000/customerservice/go-out-apply",
            method: "POST",
            data: {
              id: null,
              customerId: submitData.customerId,
              caregiverId: null,
              reason: submitData.reason,
              goOutTime: common_vendor.dayjs(submitData.outingTime).toISOString(),
              expectedReturnTime: common_vendor.dayjs(submitData.expectedReturnTime).toISOString(),
              applyTime: common_vendor.dayjs().toISOString(),
              approveStatus: "待审核",
              approveUserId: null,
              approveTime: null,
              remark: "",
              comebackTime: null
            },
            header: {
              "Content-Type": "application/json",
              token
            },
            success: resolve,
            fail: reject
          });
        });
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("log", "at pages/customer/outingApply.vue:174", "API响应:", res);
        if (res.statusCode === 200 && res.data && res.data.code === 200) {
          common_vendor.index.showToast({ title: "外出申请提交成功", icon: "success" });
          setTimeout(() => {
            common_vendor.index.navigateBack();
          }, 800);
        } else {
          const errorMsg = ((_a = res.data) == null ? void 0 : _a.msg) || ((_b = res.data) == null ? void 0 : _b.message) || "提交失败";
          common_vendor.index.showToast({ title: errorMsg, icon: "none" });
        }
      } catch (error) {
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("error", "at pages/customer/outingApply.vue:187", "提交外出申请失败:", error);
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
    b: $data.form.reason,
    c: common_vendor.o(($event) => $data.form.reason = $event.detail.value),
    d: common_vendor.t($data.form.outingDate || "选择外出日期"),
    e: $data.form.outingDate,
    f: common_vendor.o((...args) => $options.onOutingDateChange && $options.onOutingDateChange(...args)),
    g: common_vendor.t($data.form.outingTime || "选择外出时间"),
    h: $data.form.outingTime,
    i: common_vendor.o((...args) => $options.onOutingTimeChange && $options.onOutingTimeChange(...args)),
    j: common_vendor.t($data.form.expectedReturnDate || "选择预计回院日期"),
    k: $data.form.expectedReturnDate,
    l: common_vendor.o((...args) => $options.onReturnDateChange && $options.onReturnDateChange(...args)),
    m: common_vendor.t($data.form.expectedReturnTime || "选择预计回院时间"),
    n: $data.form.expectedReturnTime,
    o: common_vendor.o((...args) => $options.onReturnTimeChange && $options.onReturnTimeChange(...args)),
    p: common_vendor.o((...args) => $options.submitForm && $options.submitForm(...args)),
    q: common_vendor.o((...args) => $options.goBack && $options.goBack(...args))
  };
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/customer/outingApply.js.map
