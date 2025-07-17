"use strict";
const common_vendor = require("../common/vendor.js");
const BASE_URL = "http://localhost:8000";
function loginApi(data) {
  return new Promise((resolve, reject) => {
    common_vendor.index.request({
      url: BASE_URL + "/userservice/login",
      method: "POST",
      data: `loginName=${encodeURIComponent(data.loginName)}&password=${encodeURIComponent(data.password)}&role=${encodeURIComponent(data.role)}`,
      header: {
        "Content-Type": "application/x-www-form-urlencoded"
      },
      success: (res) => resolve([null, res]),
      fail: (err) => resolve([err, null])
    });
  });
}
exports.loginApi = loginApi;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/api.js.map
