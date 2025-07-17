"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = {
  data() {
    return {
      searchName: "",
      customerList: [],
      page: 1,
      size: 10,
      total: 0
    };
  },
  onLoad() {
    this.searchName = "";
    this.handleSearch();
  },
  setup() {
    const showRecordDialog = common_vendor.ref(false);
    const recordList = common_vendor.ref([]);
    const recordLoading = common_vendor.ref(false);
    const currentCustomerId = common_vendor.ref(null);
    async function fetchNurseRecords(customerId) {
      recordLoading.value = true;
      recordList.value = [];
      try {
        const token = common_vendor.index.getStorageSync("token");
        const res = await new Promise((resolve, reject) => {
          common_vendor.index.request({
            url: `http://localhost:9000/careservice/record-list`,
            method: "GET",
            data: { customerId },
            header: { token },
            success: resolve,
            fail: reject
          });
        });
        if (res.data && res.data.code === 200) {
          recordList.value = res.data.result || [];
        } else {
          recordList.value = [];
        }
      } catch (e) {
        recordList.value = [];
      } finally {
        recordLoading.value = false;
      }
    }
    function openRecordDialog(customerId) {
      currentCustomerId.value = customerId;
      showRecordDialog.value = true;
      fetchNurseRecords(customerId);
    }
    function closeRecordDialog() {
      showRecordDialog.value = false;
      recordList.value = [];
      currentCustomerId.value = null;
    }
    return {
      showRecordDialog,
      recordList,
      recordLoading,
      currentCustomerId,
      fetchNurseRecords,
      openRecordDialog,
      closeRecordDialog
    };
  },
  methods: {
    async handleSearch() {
      const token = common_vendor.index.getStorageSync("token");
      const res = await new Promise((resolve, reject) => {
        common_vendor.index.request({
          url: "http://localhost:7000/customerservice/customers-by-caregiverId",
          method: "GET",
          data: {
            page: this.page,
            size: this.size,
            name: this.searchName,
            signal: 1
          },
          header: { token },
          success: resolve,
          fail: reject
        });
      });
      const data = res.data;
      const newList = (data.result.list || []).map((item) => ({
        id: item.customer.id,
        name: item.customer.name,
        phone: item.customer.phone,
        familyPhone: item.customer.familyContact,
        gender: item.customer.gender,
        age: item.customer.age,
        // ✅ 加上年龄
        status: item.customer.status,
        // ✅ 加上状态
        building: item.buildingName,
        roomName: item.roomName,
        bedNo: item.bedNumber
      }));
      this.total = data.result.total;
      this.customerList = newList;
    },
    handleReset() {
      this.searchName = "";
      this.page = 1;
      this.handleSearch();
    },
    goDetail(item) {
      common_vendor.index.navigateTo({
        url: `/pages/customer/detail?id=${item.id}&status=${encodeURIComponent(item.status)}`
      });
    },
    goToRecord(item) {
      common_vendor.index.navigateTo({
        url: `/pages/customer/record?id=${item.id}&name=${encodeURIComponent(item.name)}`
      });
    },
    goToOutingApply(item) {
      common_vendor.index.navigateTo({
        url: `/pages/customer/outingApply?id=${item.id}&name=${encodeURIComponent(item.name)}`
      });
    },
    goToCheckoutApply(item) {
      common_vendor.index.navigateTo({
        url: `/pages/customer/checkoutApply?id=${item.id}&name=${encodeURIComponent(item.name)}`
      });
    },
    goToDietConfig(item) {
      common_vendor.index.navigateTo({
        url: `/pages/customer/dietConfig?id=${item.id}&name=${encodeURIComponent(item.name)}`
      });
    },
    getCustomerStatusTag(status) {
      return "";
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return common_vendor.e({
    a: common_vendor.o((...args) => $options.handleSearch && $options.handleSearch(...args)),
    b: $data.searchName,
    c: common_vendor.o(($event) => $data.searchName = $event.detail.value),
    d: common_vendor.o((...args) => $options.handleSearch && $options.handleSearch(...args)),
    e: common_vendor.o((...args) => $options.handleReset && $options.handleReset(...args)),
    f: $data.customerList.length === 0
  }, $data.customerList.length === 0 ? {} : {}, {
    g: common_vendor.f($data.customerList, (item, k0, i0) => {
      return {
        a: common_vendor.t(item.name),
        b: common_vendor.t(item.gender === "男" || item.gender === 1 || item.gender === "1" ? "男" : item.gender === "女" || item.gender === 2 || item.gender === "2" ? "女" : "未知"),
        c: common_vendor.n(item.gender === "男" || item.gender === 1 || item.gender === "1" ? "male" : item.gender === "女" || item.gender === 2 || item.gender === "2" ? "female" : "unknown"),
        d: common_vendor.t(item.status || "未知"),
        e: common_vendor.t(item.age ? item.age + "岁" : "--"),
        f: common_vendor.t(item.phone || "无"),
        g: common_vendor.t(item.familyPhone || "无"),
        h: common_vendor.t(item.building || "无"),
        i: common_vendor.t(item.roomName || "无"),
        j: common_vendor.t(item.bedNo || "无"),
        k: common_vendor.o(($event) => $options.goDetail(item), item.id),
        l: common_vendor.o(($event) => $options.goToRecord(item), item.id),
        m: item.status === "外出" ? 1 : "",
        n: common_vendor.s(item.status === "外出" ? "pointer-events: none; opacity: 0.5;" : ""),
        o: common_vendor.o(($event) => item.status !== "外出" && $options.goToOutingApply(item), item.id),
        p: common_vendor.o(($event) => $options.goToCheckoutApply(item), item.id),
        q: common_vendor.o(($event) => $options.goToDietConfig(item), item.id),
        r: item.id
      };
    })
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/customer/index.js.map
