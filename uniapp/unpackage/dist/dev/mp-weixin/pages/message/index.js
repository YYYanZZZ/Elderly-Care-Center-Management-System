"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = {
  data() {
    return {
      tasks: []
    };
  },
  onLoad() {
    this.getTasks();
  },
  methods: {
    async getTasks() {
      const token = common_vendor.index.getStorageSync("token");
      common_vendor.index.request({
        url: "http://localhost:9000/careservice/tasks",
        method: "GET",
        header: { token },
        success: (res) => {
          if (res.data && res.data.code === 200) {
            this.tasks = res.data.result || [];
          } else {
            this.tasks = [];
            common_vendor.index.showToast({ title: "获取工作提醒失败", icon: "none" });
          }
        },
        fail: () => {
          this.tasks = [];
          common_vendor.index.showToast({ title: "网络错误", icon: "none" });
        }
      });
    },
    formatTime(timeStr) {
      if (!timeStr)
        return "暂无记录";
      const date = new Date(timeStr);
      return date.toLocaleString("zh-CN", {
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
        hour: "2-digit",
        minute: "2-digit"
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return common_vendor.e({
    a: common_vendor.t($data.tasks.filter((item) => item.needCare).length),
    b: $data.tasks.length === 0
  }, $data.tasks.length === 0 ? {} : {
    c: common_vendor.f($data.tasks, (task, k0, i0) => {
      return {
        a: common_vendor.t(task.customerName),
        b: common_vendor.t(task.needCare ? "需要护理" : "已完成"),
        c: common_vendor.n(task.needCare ? "tag-warning" : "tag-success"),
        d: common_vendor.t(task.projectName),
        e: common_vendor.t(task.executionCycle),
        f: common_vendor.t(task.executionTimes),
        g: common_vendor.t($options.formatTime(task.lastCareTime)),
        h: common_vendor.t(task.careStatus),
        i: task.detailId,
        j: common_vendor.n(task.needCare ? "urgent" : "")
      };
    })
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/message/index.js.map
