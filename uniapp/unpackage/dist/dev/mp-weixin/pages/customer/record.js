"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = {
  data() {
    return {
      recordList: [],
      loading: false,
      customerName: "",
      customerId: "",
      showRemoveDialog: false,
      selectedRecord: null
    };
  },
  methods: {
    formatDate(dateStr) {
      if (!dateStr)
        return "";
      const date = new Date(dateStr);
      return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, "0")}-${date.getDate().toString().padStart(2, "0")} ${date.getHours().toString().padStart(2, "0")}:${date.getMinutes().toString().padStart(2, "0")}`;
    },
    loadRecords() {
      this.loading = true;
      this.recordList = [];
      const token = common_vendor.index.getStorageSync("token");
      common_vendor.index.request({
        url: "http://localhost:9000/careservice/record-list",
        method: "GET",
        data: {
          customerId: this.customerId,
          caregiver: 1,
          page: 1,
          size: 20
        },
        header: { token },
        success: (res) => {
          if (res.data && res.data.code === 200) {
            this.recordList = res.data.result.records || [];
          } else {
            this.recordList = [];
            common_vendor.index.showToast({ title: "获取失败", icon: "none" });
          }
        },
        fail: () => {
          this.recordList = [];
          common_vendor.index.showToast({ title: "网络错误", icon: "none" });
        },
        complete: () => {
          this.loading = false;
        }
      });
    },
    openRemoveDialog(item) {
      if (item.isDeleted === 1) {
        common_vendor.index.showToast({ title: "该记录已被移除", icon: "none" });
        return;
      }
      this.selectedRecord = item;
      this.showRemoveDialog = true;
    },
    closeRemoveDialog() {
      this.showRemoveDialog = false;
      this.selectedRecord = null;
    },
    confirmRemove() {
      if (!this.selectedRecord)
        return;
      const id = this.selectedRecord.id;
      common_vendor.index.request({
        url: `http://localhost:9000/careservice/delete-record?id=${id}`,
        method: "POST",
        success: (res) => {
          if (res.data && res.data.code === 200) {
            common_vendor.index.showToast({ title: "记录已移除", icon: "success" });
            this.closeRemoveDialog();
            this.loadRecords();
          } else {
            common_vendor.index.showToast({ title: res.data.message || "移除失败", icon: "none" });
          }
        },
        fail: () => {
          common_vendor.index.showToast({ title: "网络错误", icon: "none" });
        }
      });
    }
  },
  onLoad(options) {
    this.customerId = options.id;
    this.customerName = decodeURIComponent(options.name || "");
    this.loadRecords();
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return common_vendor.e({
    a: common_vendor.t($data.customerName),
    b: $data.loading
  }, $data.loading ? {} : $data.recordList.length === 0 ? {} : {
    d: common_vendor.f($data.recordList, (item, k0, i0) => {
      return {
        a: common_vendor.t(item.projectName),
        b: common_vendor.t(item.isDeleted === 1 ? "已移除" : "移除"),
        c: item.isDeleted === 1,
        d: common_vendor.o(($event) => $options.openRemoveDialog(item), item.id),
        e: common_vendor.t(item.caregiverName),
        f: common_vendor.t($options.formatDate(item.careStartTime)),
        g: common_vendor.t($options.formatDate(item.careEndTime)),
        h: common_vendor.t(item.recordTime),
        i: common_vendor.t(item.quantity),
        j: common_vendor.t(item.mark || "无"),
        k: item.id
      };
    })
  }, {
    c: $data.recordList.length === 0,
    e: $data.showRemoveDialog
  }, $data.showRemoveDialog ? {
    f: common_vendor.o((...args) => $options.closeRemoveDialog && $options.closeRemoveDialog(...args)),
    g: common_vendor.o((...args) => $options.confirmRemove && $options.confirmRemove(...args)),
    h: common_vendor.o((...args) => $options.closeRemoveDialog && $options.closeRemoveDialog(...args))
  } : {});
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/customer/record.js.map
