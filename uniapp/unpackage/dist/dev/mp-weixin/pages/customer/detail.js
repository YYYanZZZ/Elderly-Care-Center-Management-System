"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = {
  data() {
    return {
      projectList: [],
      loadingProject: false,
      showCareDialog: false,
      selectedProject: null,
      careForm: {
        projectName: "",
        startDate: "",
        startTimePart: "",
        endDate: "",
        endTimePart: "",
        startTime: "",
        endTime: "",
        duration: "",
        careCount: 1,
        remark: ""
      },
      customerId: "",
      startTimestamp: null,
      endTimestamp: null,
      customerInfo: null,
      customerStatus: "未知",
      outingDialogVisible: false,
      outingForm: {
        reason: "",
        outingTime: "",
        expectedReturnTime: ""
      }
    };
  },
  onLoad(options) {
    const id = options.id;
    this.customerId = id;
    if (options.status) {
      this.customerStatus = decodeURIComponent(options.status);
    }
    this.fetchProjectList(id);
  },
  methods: {
    async fetchCustomerInfo(id) {
      const token = common_vendor.index.getStorageSync("token");
      const res = await new Promise((resolve, reject) => {
        common_vendor.index.request({
          url: `http://localhost:7000/customerservice/customer-detail`,
          method: "GET",
          data: { id },
          header: { token },
          success: resolve,
          fail: reject
        });
      });
      if (res.data && res.data.code === 200) {
        this.customerInfo = res.data.result;
      } else {
        this.customerInfo = null;
      }
    },
    async fetchProjectList(customerId) {
      this.loadingProject = true;
      this.projectList = [];
      try {
        const token = common_vendor.index.getStorageSync("token");
        const res = await new Promise((resolve, reject) => {
          common_vendor.index.request({
            url: `http://localhost:9000/careservice/query-ones-project`,
            method: "GET",
            data: { customerId },
            header: { token },
            success: resolve,
            fail: reject
          });
        });
        const data = res.data;
        const arr = Array.isArray(data.result) ? data.result : data.result && data.result.list ? data.result.list : [];
        this.projectList = arr.map((item) => {
          var _a, _b, _c;
          return {
            id: ((_a = item.clientProjectDetail) == null ? void 0 : _a.id) || item.id,
            projectName: item.projectName,
            executionCycle: item.executionCycle,
            executionTimes: item.executionTimes,
            quantity: ((_b = item.clientProjectDetail) == null ? void 0 : _b.quantity) || 0,
            endDate: ((_c = item.clientProjectDetail) == null ? void 0 : _c.endDate) || "",
            status: item.status
          };
        });
      } catch (e) {
        this.projectList = [];
      } finally {
        this.loadingProject = false;
      }
    },
    formatDate(dateStr) {
      if (!dateStr)
        return "";
      const date = new Date(dateStr);
      return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, "0")}-${date.getDate().toString().padStart(2, "0")}`;
    },
    formatPickerDatetime(ts) {
      const date = new Date(ts);
      if (isNaN(date))
        return "";
      const y = date.getFullYear();
      const m = (date.getMonth() + 1).toString().padStart(2, "0");
      const d = date.getDate().toString().padStart(2, "0");
      const h = date.getHours().toString().padStart(2, "0");
      const min = date.getMinutes().toString().padStart(2, "0");
      return `${y}-${m}-${d} ${h}:${min}`;
    },
    onStartDateChange(e) {
      this.careForm.startDate = e.detail.value;
      this.updateStartTime();
    },
    onStartTimePartChange(e) {
      this.careForm.startTimePart = e.detail.value;
      this.updateStartTime();
    },
    onEndDateChange(e) {
      this.careForm.endDate = e.detail.value;
      this.updateEndTime();
    },
    onEndTimePartChange(e) {
      this.careForm.endTimePart = e.detail.value;
      this.updateEndTime();
    },
    updateStartTime() {
      if (this.careForm.startDate && this.careForm.startTimePart) {
        this.careForm.startTime = `${this.careForm.startDate} ${this.careForm.startTimePart}`;
        this.calculateDuration();
      }
    },
    updateEndTime() {
      if (this.careForm.endDate && this.careForm.endTimePart) {
        this.careForm.endTime = `${this.careForm.endDate} ${this.careForm.endTimePart}`;
        this.calculateDuration();
      }
    },
    calculateDuration() {
      if (this.careForm.startTime && this.careForm.endTime) {
        const startDate = new Date(this.careForm.startTime);
        const endDate = new Date(this.careForm.endTime);
        if (endDate < startDate) {
          common_vendor.index.showToast({ title: "结束时间不能早于开始时间", icon: "none" });
          this.careForm.endTime = "";
          this.careForm.duration = "";
          return;
        }
        const diffHours = (endDate.getTime() - startDate.getTime()) / (1e3 * 60 * 60);
        this.careForm.duration = diffHours.toFixed(1) + "小时";
      } else {
        this.careForm.duration = "";
      }
    },
    setNow(type) {
      const now = /* @__PURE__ */ new Date();
      const y = now.getFullYear();
      const m = (now.getMonth() + 1).toString().padStart(2, "0");
      const d = now.getDate().toString().padStart(2, "0");
      const dateStr = `${y}-${m}-${d}`;
      const h = now.getHours().toString().padStart(2, "0");
      const min = now.getMinutes().toString().padStart(2, "0");
      const timeStr = `${h}:${min}`;
      if (type === "start") {
        this.careForm.startDate = dateStr;
        this.careForm.startTimePart = timeStr;
        this.careForm.startTime = `${dateStr} ${timeStr}`;
      } else {
        this.careForm.endDate = dateStr;
        this.careForm.endTimePart = timeStr;
        this.careForm.endTime = `${dateStr} ${timeStr}`;
      }
    },
    canCare(item) {
      if (this.customerStatus !== "在住")
        return false;
      const now = /* @__PURE__ */ new Date();
      const endDate = new Date(item.endDate);
      if (item.quantity <= 0)
        return false;
      if (endDate < now)
        return false;
      return true;
    },
    careReason(item) {
      if (this.customerStatus !== "在住") {
        return `该客户状态为"${this.customerStatus}", 无法护理`;
      }
      const now = /* @__PURE__ */ new Date();
      const endDate = new Date(item.endDate);
      if (item.quantity <= 0)
        return "已欠费，无法护理";
      if (endDate < now)
        return "已过期，无法护理";
      return "";
    },
    handleCare(item) {
      if (!this.canCare(item)) {
        common_vendor.index.showToast({
          title: this.careReason(item),
          icon: "none"
        });
        return;
      }
      this.openCareDialog(item);
    },
    openCareDialog(item) {
      this.selectedProject = item;
      const now = /* @__PURE__ */ new Date();
      const y = now.getFullYear();
      const m = (now.getMonth() + 1).toString().padStart(2, "0");
      const d = now.getDate().toString().padStart(2, "0");
      const dateStr = `${y}-${m}-${d}`;
      const h = now.getHours().toString().padStart(2, "0");
      const min = now.getMinutes().toString().padStart(2, "0");
      const timeStr = `${h}:${min}`;
      this.careForm = {
        projectName: item.projectName,
        startDate: dateStr,
        startTimePart: timeStr,
        endDate: dateStr,
        endTimePart: timeStr,
        startTime: `${dateStr} ${timeStr}`,
        endTime: `${dateStr} ${timeStr}`,
        duration: "0.0小时",
        careCount: 1,
        remark: ""
      };
      this.showCareDialog = true;
    },
    closeCareDialog() {
      this.showCareDialog = false;
      this.selectedProject = null;
    },
    async submitCare() {
      var _a;
      if (!this.careForm.startDate || !this.careForm.startTimePart || !this.careForm.endDate || !this.careForm.endTimePart) {
        common_vendor.index.showToast({ title: "请选择完整的开始和结束日期时间", icon: "none" });
        return;
      }
      const startDateTime = `${this.careForm.startDate}T${this.careForm.startTimePart}:00`;
      const endDateTime = `${this.careForm.endDate}T${this.careForm.endTimePart}:00`;
      if (!this.careForm.careCount || this.careForm.careCount <= 0) {
        common_vendor.index.showToast({ title: "护理数量必须大于0", icon: "none" });
        return;
      }
      if (this.careForm.careCount > (((_a = this.selectedProject) == null ? void 0 : _a.quantity) || 0)) {
        common_vendor.index.showToast({ title: "护理数量不能超过剩余次数", icon: "none" });
        return;
      }
      const requestData = {
        detailId: this.selectedProject.id,
        customerId: this.customerId,
        careStartTime: startDateTime,
        careEndTime: endDateTime,
        recordTime: this.careForm.duration,
        quantity: this.careForm.careCount,
        mark: this.careForm.remark || ""
      };
      common_vendor.index.__f__("log", "at pages/customer/detail.vue:368", "提交护理记录参数:", requestData);
      const token = common_vendor.index.getStorageSync("token");
      try {
        const res = await new Promise((resolve, reject) => {
          common_vendor.index.request({
            url: "http://localhost:9000/careservice/add-nurse-record",
            method: "POST",
            header: {
              token,
              "Content-Type": "application/json"
            },
            data: requestData,
            success: resolve,
            fail: reject
          });
        });
        common_vendor.index.__f__("log", "at pages/customer/detail.vue:386", "护理记录提交响应:", res);
        if (res.data && res.data.code === 200) {
          common_vendor.index.showToast({ title: "护理记录添加成功", icon: "success" });
          this.closeCareDialog();
          this.fetchProjectList(this.customerId);
        } else {
          common_vendor.index.__f__("log", "at pages/customer/detail.vue:393", "护理记录提交失败，后端返回:", res.data);
          common_vendor.index.showToast({ title: res.data.message || "提交失败", icon: "none" });
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/customer/detail.vue:397", "护理记录提交失败:", error);
        common_vendor.index.showToast({ title: "网络错误", icon: "none" });
      }
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  var _a, _b;
  return common_vendor.e({
    a: common_vendor.t($data.customerStatus),
    b: $data.loadingProject
  }, $data.loadingProject ? {} : $data.projectList.length === 0 ? {} : {
    d: common_vendor.f($data.projectList, (item, k0, i0) => {
      return common_vendor.e({
        a: common_vendor.t(item.projectName),
        b: common_vendor.t(item.quantity),
        c: common_vendor.t(item.executionCycle),
        d: common_vendor.t(item.executionTimes),
        e: common_vendor.t($options.formatDate(item.endDate)),
        f: !$options.canCare(item),
        g: common_vendor.o(($event) => $options.handleCare(item), item.id),
        h: !$options.canCare(item)
      }, !$options.canCare(item) ? {
        i: common_vendor.t($options.careReason(item))
      } : {}, {
        j: item.id
      });
    })
  }, {
    c: $data.projectList.length === 0,
    e: $data.showCareDialog
  }, $data.showCareDialog ? {
    f: $data.careForm.projectName,
    g: common_vendor.o(($event) => $data.careForm.projectName = $event.detail.value),
    h: common_vendor.t($data.careForm.startDate || "选择开始日期"),
    i: $data.careForm.startDate,
    j: common_vendor.o((...args) => $options.onStartDateChange && $options.onStartDateChange(...args)),
    k: common_vendor.t($data.careForm.startTimePart || "选择开始时间"),
    l: $data.careForm.startTimePart,
    m: common_vendor.o((...args) => $options.onStartTimePartChange && $options.onStartTimePartChange(...args)),
    n: common_vendor.o(($event) => $options.setNow("start")),
    o: common_vendor.t($data.careForm.endDate || "选择结束日期"),
    p: $data.careForm.endDate,
    q: common_vendor.o((...args) => $options.onEndDateChange && $options.onEndDateChange(...args)),
    r: common_vendor.t($data.careForm.endTimePart || "选择结束时间"),
    s: $data.careForm.endTimePart,
    t: common_vendor.o((...args) => $options.onEndTimePartChange && $options.onEndTimePartChange(...args)),
    v: common_vendor.o(($event) => $options.setNow("end")),
    w: $data.careForm.duration,
    x: common_vendor.o(($event) => $data.careForm.duration = $event.detail.value),
    y: ((_a = $data.selectedProject) == null ? void 0 : _a.quantity) || 1,
    z: $data.careForm.careCount,
    A: common_vendor.o(common_vendor.m(($event) => $data.careForm.careCount = $event.detail.value, {
      number: true
    })),
    B: common_vendor.t(((_b = $data.selectedProject) == null ? void 0 : _b.quantity) || 0),
    C: $data.careForm.remark,
    D: common_vendor.o(($event) => $data.careForm.remark = $event.detail.value),
    E: common_vendor.o((...args) => $options.closeCareDialog && $options.closeCareDialog(...args)),
    F: common_vendor.o((...args) => $options.submitCare && $options.submitCare(...args))
  } : {});
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/customer/detail.js.map
