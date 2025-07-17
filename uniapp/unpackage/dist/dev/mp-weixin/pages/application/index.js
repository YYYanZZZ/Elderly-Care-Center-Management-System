"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = {
  data() {
    return {
      activeTab: "outing",
      // 外出申请相关
      outingSearchQuery: "",
      outingList: [],
      outingTotal: 0,
      outingPage: 1,
      outingSize: 10,
      outingLoading: false,
      // 退住申请相关
      checkoutSearchQuery: "",
      checkoutList: [],
      checkoutTotal: 0,
      checkoutPage: 1,
      checkoutSize: 10,
      checkoutLoading: false
    };
  },
  onLoad() {
    this.loadOutingList();
  },
  methods: {
    switchTab(tab) {
      this.activeTab = tab;
      if (tab === "outing" && this.outingList.length === 0) {
        this.loadOutingList();
      } else if (tab === "checkout" && this.checkoutList.length === 0) {
        this.loadCheckoutList();
      }
    },
    // 外出申请相关方法
    async loadOutingList() {
      this.outingLoading = true;
      try {
        const token = common_vendor.index.getStorageSync("token");
        const requestData = {
          pageNum: this.outingPage,
          pageSize: this.outingSize,
          signal: 1
        };
        if (this.outingSearchQuery && this.outingSearchQuery.trim() !== "") {
          requestData.customerName = this.outingSearchQuery.trim();
        }
        const res = await new Promise((resolve, reject) => {
          common_vendor.index.request({
            url: "http://localhost:7000/customerservice/go-out-list",
            method: "GET",
            data: requestData,
            header: { token },
            success: resolve,
            fail: reject
          });
        });
        if (res.data && res.data.code === 200 && res.data.result) {
          const result = res.data.result;
          if (Array.isArray(result)) {
            this.outingList = result;
            this.outingTotal = result.length;
          } else if (result.list && Array.isArray(result.list)) {
            this.outingList = result.list;
            this.outingTotal = result.total || result.list.length;
          } else {
            this.outingList = Array.isArray(result) ? result : [];
            this.outingTotal = result.total || 0;
          }
        } else {
          this.outingList = [];
          this.outingTotal = 0;
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/application/index.vue:280", "获取外出申请列表失败:", error);
        this.outingList = [];
        this.outingTotal = 0;
      } finally {
        this.outingLoading = false;
      }
    },
    handleOutingSearch() {
      this.outingPage = 1;
      this.loadOutingList();
    },
    handleOutingReset() {
      this.outingSearchQuery = "";
      this.outingPage = 1;
      this.loadOutingList();
    },
    handleOutingPageChange(page) {
      this.outingPage = page;
      this.loadOutingList();
    },
    // 退住申请相关方法
    async loadCheckoutList() {
      this.checkoutLoading = true;
      try {
        const token = common_vendor.index.getStorageSync("token");
        const requestData = {
          pageNum: this.checkoutPage,
          pageSize: this.checkoutSize,
          signal: 1
        };
        if (this.checkoutSearchQuery && this.checkoutSearchQuery.trim() !== "") {
          requestData.customerName = this.checkoutSearchQuery.trim();
        }
        const res = await new Promise((resolve, reject) => {
          common_vendor.index.request({
            url: "http://localhost:7000/customerservice/check-out-list",
            method: "GET",
            data: requestData,
            header: { token },
            success: resolve,
            fail: reject
          });
        });
        if (res.data && res.data.code === 200 && res.data.result) {
          const result = res.data.result;
          if (Array.isArray(result)) {
            this.checkoutList = result;
            this.checkoutTotal = result.length;
          } else if (result.list && Array.isArray(result.list)) {
            this.checkoutList = result.list;
            this.checkoutTotal = result.total || result.list.length;
          } else {
            this.checkoutList = Array.isArray(result) ? result : [];
            this.checkoutTotal = result.total || 0;
          }
        } else {
          this.checkoutList = [];
          this.checkoutTotal = 0;
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/application/index.vue:349", "获取退住申请列表失败:", error);
        this.checkoutList = [];
        this.checkoutTotal = 0;
      } finally {
        this.checkoutLoading = false;
      }
    },
    handleCheckoutSearch() {
      this.checkoutPage = 1;
      this.loadCheckoutList();
    },
    handleCheckoutReset() {
      this.checkoutSearchQuery = "";
      this.checkoutPage = 1;
      this.loadCheckoutList();
    },
    handleCheckoutPageChange(page) {
      this.checkoutPage = page;
      this.loadCheckoutList();
    },
    // 通用方法
    getStatusClass(status) {
      switch (status) {
        case "待审核":
          return "status-pending";
        case "通过":
          return "status-approved";
        case "不通过":
          return "status-rejected";
        default:
          return "status-pending";
      }
    },
    getStatusText(status) {
      switch (status) {
        case "待审核":
          return "待审核";
        case "通过":
          return "已通过";
        case "不通过":
          return "已拒绝";
        default:
          return "待审核";
      }
    },
    getConfirmClass(isConfirmed) {
      return isConfirmed === "确认" ? "confirmed" : "unconfirmed";
    },
    formatDateTime(dateStr) {
      if (!dateStr)
        return "--";
      const date = new Date(dateStr);
      return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, "0")}-${date.getDate().toString().padStart(2, "0")} ${date.getHours().toString().padStart(2, "0")}:${date.getMinutes().toString().padStart(2, "0")}`;
    },
    resubmitApplication(item) {
      var _a, _b;
      const customerId = ((_a = item.goOutApply) == null ? void 0 : _a.customerId) || item.customerId;
      const customerName = item.customerName || ((_b = item.customer) == null ? void 0 : _b.name) || "未知客户";
      common_vendor.index.navigateTo({
        url: `/pages/customer/outingApply?id=${customerId}&name=${encodeURIComponent(customerName)}&resubmit=true`
      });
    },
    resubmitCheckoutApplication(item) {
      var _a, _b;
      const customerId = ((_a = item.checkOutApply) == null ? void 0 : _a.customerId) || item.customerId;
      const customerName = item.customerName || ((_b = item.customer) == null ? void 0 : _b.name) || "未知客户";
      common_vendor.index.navigateTo({
        url: `/pages/customer/checkoutApply?id=${customerId}&name=${encodeURIComponent(customerName)}&resubmit=true`
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return common_vendor.e({
    a: $data.activeTab === "outing" ? 1 : "",
    b: common_vendor.o(($event) => $options.switchTab("outing")),
    c: $data.activeTab === "checkout" ? 1 : "",
    d: common_vendor.o(($event) => $options.switchTab("checkout")),
    e: $data.activeTab === "outing"
  }, $data.activeTab === "outing" ? common_vendor.e({
    f: common_vendor.o((...args) => $options.handleOutingSearch && $options.handleOutingSearch(...args)),
    g: $data.outingSearchQuery,
    h: common_vendor.o(($event) => $data.outingSearchQuery = $event.detail.value),
    i: common_vendor.o((...args) => $options.handleOutingSearch && $options.handleOutingSearch(...args)),
    j: common_vendor.o((...args) => $options.handleOutingReset && $options.handleOutingReset(...args)),
    k: $data.outingLoading
  }, $data.outingLoading ? {} : $data.outingList.length === 0 ? {} : {
    m: common_vendor.f($data.outingList, (item, k0, i0) => {
      var _a, _b, _c, _d, _e, _f, _g, _h, _i, _j, _k, _l;
      return common_vendor.e({
        a: common_vendor.t(item.customerName || ((_a = item.customer) == null ? void 0 : _a.name) || "未知客户"),
        b: common_vendor.t($options.getStatusText(((_b = item.goOutApply) == null ? void 0 : _b.approveStatus) || item.approveStatus)),
        c: common_vendor.n($options.getStatusClass(((_c = item.goOutApply) == null ? void 0 : _c.approveStatus) || item.approveStatus)),
        d: common_vendor.t(((_d = item.goOutApply) == null ? void 0 : _d.reason) || item.reason || "无"),
        e: common_vendor.t($options.formatDateTime(((_e = item.goOutApply) == null ? void 0 : _e.goOutTime) || item.goOutTime)),
        f: common_vendor.t($options.formatDateTime(((_f = item.goOutApply) == null ? void 0 : _f.expectedReturnTime) || item.expectedReturnTime)),
        g: common_vendor.t($options.formatDateTime(((_g = item.goOutApply) == null ? void 0 : _g.comebackTime) || item.comebackTime) || "未回院"),
        h: common_vendor.t((((_h = item.goOutApply) == null ? void 0 : _h.isConfirmed) || item.isConfirmed) === "确认" ? "已确认" : "未确认"),
        i: common_vendor.n($options.getConfirmClass(((_i = item.goOutApply) == null ? void 0 : _i.isConfirmed) || item.isConfirmed)),
        j: common_vendor.t(((_j = item.goOutApply) == null ? void 0 : _j.approveUserId) || item.approveUserId || "未审核"),
        k: (((_k = item.goOutApply) == null ? void 0 : _k.approveStatus) || item.approveStatus) === "不通过"
      }, (((_l = item.goOutApply) == null ? void 0 : _l.approveStatus) || item.approveStatus) === "不通过" ? {
        l: common_vendor.o(($event) => $options.resubmitApplication(item), item.goOutApply ? item.goOutApply.id : item.id)
      } : {}, {
        m: item.goOutApply ? item.goOutApply.id : item.id
      });
    })
  }, {
    l: $data.outingList.length === 0,
    n: $data.outingTotal > 0
  }, $data.outingTotal > 0 ? {
    o: common_vendor.t($data.outingTotal),
    p: $data.outingPage <= 1,
    q: common_vendor.o(($event) => $options.handleOutingPageChange($data.outingPage - 1)),
    r: common_vendor.t($data.outingPage),
    s: common_vendor.t(Math.ceil($data.outingTotal / $data.outingSize)),
    t: $data.outingPage >= Math.ceil($data.outingTotal / $data.outingSize),
    v: common_vendor.o(($event) => $options.handleOutingPageChange($data.outingPage + 1))
  } : {}) : {}, {
    w: $data.activeTab === "checkout"
  }, $data.activeTab === "checkout" ? common_vendor.e({
    x: common_vendor.o((...args) => $options.handleCheckoutSearch && $options.handleCheckoutSearch(...args)),
    y: $data.checkoutSearchQuery,
    z: common_vendor.o(($event) => $data.checkoutSearchQuery = $event.detail.value),
    A: common_vendor.o((...args) => $options.handleCheckoutSearch && $options.handleCheckoutSearch(...args)),
    B: common_vendor.o((...args) => $options.handleCheckoutReset && $options.handleCheckoutReset(...args)),
    C: $data.checkoutLoading
  }, $data.checkoutLoading ? {} : $data.checkoutList.length === 0 ? {} : {
    E: common_vendor.f($data.checkoutList, (item, k0, i0) => {
      var _a, _b, _c, _d, _e, _f, _g, _h, _i;
      return common_vendor.e({
        a: common_vendor.t(item.customerName || ((_a = item.customer) == null ? void 0 : _a.name) || "未知客户"),
        b: common_vendor.t($options.getStatusText(((_b = item.checkOutApply) == null ? void 0 : _b.approveStatus) || item.approveStatus)),
        c: common_vendor.n($options.getStatusClass(((_c = item.checkOutApply) == null ? void 0 : _c.approveStatus) || item.approveStatus)),
        d: common_vendor.t(((_d = item.checkOutApply) == null ? void 0 : _d.reason) || item.reason || "无"),
        e: common_vendor.t($options.formatDateTime(((_e = item.checkOutApply) == null ? void 0 : _e.checkOutTime) || item.checkOutTime)),
        f: common_vendor.t($options.formatDateTime(((_f = item.checkOutApply) == null ? void 0 : _f.applyTime) || item.applyTime)),
        g: common_vendor.t(((_g = item.checkOutApply) == null ? void 0 : _g.approveUserId) || item.approveUserId || "未审核"),
        h: (((_h = item.checkOutApply) == null ? void 0 : _h.approveStatus) || item.approveStatus) === "不通过"
      }, (((_i = item.checkOutApply) == null ? void 0 : _i.approveStatus) || item.approveStatus) === "不通过" ? {
        i: common_vendor.o(($event) => $options.resubmitCheckoutApplication(item), item.checkOutApply ? item.checkOutApply.id : item.id)
      } : {}, {
        j: item.checkOutApply ? item.checkOutApply.id : item.id
      });
    })
  }, {
    D: $data.checkoutList.length === 0,
    F: $data.checkoutTotal > 0
  }, $data.checkoutTotal > 0 ? {
    G: common_vendor.t($data.checkoutTotal),
    H: $data.checkoutPage <= 1,
    I: common_vendor.o(($event) => $options.handleCheckoutPageChange($data.checkoutPage - 1)),
    J: common_vendor.t($data.checkoutPage),
    K: common_vendor.t(Math.ceil($data.checkoutTotal / $data.checkoutSize)),
    L: $data.checkoutPage >= Math.ceil($data.checkoutTotal / $data.checkoutSize),
    M: common_vendor.o(($event) => $options.handleCheckoutPageChange($data.checkoutPage + 1))
  } : {}) : {});
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/application/index.js.map
