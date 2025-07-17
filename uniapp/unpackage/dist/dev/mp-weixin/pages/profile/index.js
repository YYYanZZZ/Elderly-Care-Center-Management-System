"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = {
  data() {
    return {
      userInfo: {
        id: null,
        username: "",
        realName: "",
        phone: "",
        avatar: "",
        roleId: 2
      },
      showEditDialog: false,
      showPasswordDialog: false,
      editForm: {
        username: "",
        realName: "",
        phone: ""
      },
      passwordForm: {
        oldPassword: "",
        newPassword: "",
        confirmPassword: ""
      },
      formErrors: {
        username: "",
        phone: ""
      },
      passwordErrors: {
        oldPassword: "",
        newPassword: "",
        confirmPassword: ""
      }
    };
  },
  onLoad() {
    if (!this.userInfo) {
      this.userInfo = { avatar: "" };
    }
    this.getUserInfo();
    const localAvatar = common_vendor.index.getStorageSync("user_avatar");
    if (localAvatar) {
      this.userInfo.avatar = localAvatar;
    }
  },
  methods: {
    // 获取用户信息
    getUserInfo() {
      const token = common_vendor.index.getStorageSync("token");
      common_vendor.index.request({
        url: "http://localhost:8000/userservice/userinfo",
        method: "GET",
        header: { token },
        success: (res) => {
          common_vendor.index.__f__("log", "at pages/profile/index.vue:260", "获取用户信息响应:", res);
          if (res.statusCode === 200 && res.data.code === 200) {
            Object.assign(this.userInfo, res.data.result || res.data.data || {});
            if (!this.userInfo.avatar) {
              const localAvatar = common_vendor.index.getStorageSync("user_avatar");
              if (localAvatar) {
                this.userInfo.avatar = localAvatar;
              }
            }
          } else {
            common_vendor.index.__f__("log", "at pages/profile/index.vue:272", "获取用户信息失败:", res.data);
            common_vendor.index.showToast({
              title: res.data.message || res.data.msg || "获取用户信息失败",
              icon: "none"
            });
          }
        },
        fail: (err) => {
          common_vendor.index.__f__("error", "at pages/profile/index.vue:280", "获取用户信息网络错误:", err);
          common_vendor.index.showToast({
            title: "网络错误，获取用户信息失败",
            icon: "none"
          });
        }
      });
    },
    // 获取角色文本
    getRoleText(roleId) {
      switch (roleId) {
        case 1:
          return "系统管理员";
        case 2:
          return "健康管家";
        case 3:
          return "人事经理";
        case 4:
          return "客户接待员";
        case 5:
          return "日常主管";
        default:
          return "健康管家";
      }
    },
    // 选择头像（本地存储base64）
    chooseAvatar() {
      common_vendor.index.chooseImage({
        count: 1,
        sizeType: ["compressed"],
        sourceType: ["album", "camera"],
        success: (res) => {
          const tempFilePath = res.tempFilePaths[0];
          common_vendor.index.getFileSystemManager().readFile({
            filePath: tempFilePath,
            encoding: "base64",
            success: (fileRes) => {
              const base64 = "data:image/png;base64," + fileRes.data;
              this.userInfo.avatar = base64;
              common_vendor.index.setStorageSync("user_avatar", base64);
              common_vendor.index.showToast({ title: "头像已更换", icon: "success" });
            },
            fail: (err) => {
              common_vendor.index.showToast({ title: "头像处理失败", icon: "none" });
            }
          });
        },
        fail: (err) => {
          common_vendor.index.__f__("log", "at pages/profile/index.vue:325", "选择头像失败:", err);
        }
      });
    },
    // 表单验证
    validateForm() {
      let isValid = true;
      const errors = {
        username: "",
        phone: ""
      };
      if (!this.editForm.username) {
        errors.username = "请输入用户名";
        isValid = false;
      } else if (this.editForm.username.length < 3) {
        errors.username = "用户名长度不能少于3位";
        isValid = false;
      }
      if (!this.editForm.phone) {
        errors.phone = "请输入手机号";
        isValid = false;
      } else if (this.editForm.phone.length !== 11) {
        errors.phone = "手机号必须是11位";
        isValid = false;
      }
      this.formErrors = errors;
      return isValid;
    },
    // 密码验证
    validatePassword() {
      let isValid = true;
      const errors = {
        oldPassword: "",
        newPassword: "",
        confirmPassword: ""
      };
      if (!this.passwordForm.oldPassword) {
        errors.oldPassword = "请输入当前密码";
        isValid = false;
      }
      if (!this.passwordForm.newPassword) {
        errors.newPassword = "请输入新密码";
        isValid = false;
      } else if (this.passwordForm.newPassword.length < 6) {
        errors.newPassword = "密码长度不能少于6位";
        isValid = false;
      }
      if (!this.passwordForm.confirmPassword) {
        errors.confirmPassword = "请确认新密码";
        isValid = false;
      } else if (this.passwordForm.confirmPassword !== this.passwordForm.newPassword) {
        errors.confirmPassword = "两次输入的密码不一致";
        isValid = false;
      }
      this.passwordErrors = errors;
      return isValid;
    },
    // 开始编辑
    startEdit() {
      this.editForm = {
        username: this.userInfo.username,
        realName: this.userInfo.realName || "",
        phone: this.userInfo.phone || ""
      };
      this.formErrors = {
        username: "",
        phone: ""
      };
      this.showEditDialog = true;
    },
    // 关闭编辑弹窗
    closeEditDialog() {
      this.showEditDialog = false;
    },
    // 关闭密码弹窗
    closePasswordDialog() {
      this.showPasswordDialog = false;
    },
    // 提交编辑
    submitEdit() {
      if (!this.validateForm())
        return;
      this.userInfo.username = this.editForm.username;
      this.userInfo.realName = this.editForm.realName;
      this.userInfo.phone = this.editForm.phone;
      this.closeEditDialog();
      common_vendor.index.showToast({ title: "信息已更新", icon: "success" });
    },
    // 提交密码修改（仅前端演示）
    submitPassword() {
      if (!this.validatePassword())
        return;
      this.closePasswordDialog();
      common_vendor.index.showToast({ title: "密码修改成功（仅本地演示）", icon: "success" });
    },
    // 显示关于我们
    showAbout() {
      common_vendor.index.showModal({
        title: "关于我们",
        content: "颐养中心健康管家小程序\n版本：1.0.0\n为您的健康生活保驾护航",
        showCancel: false
      });
    },
    // 显示帮助
    showHelp() {
      common_vendor.index.showModal({
        title: "帮助与反馈",
        content: "如有问题或建议，请联系客服：\n电话：400-123-4567\n邮箱：support@yiyang.com",
        showCancel: false
      });
    },
    // 显示退出登录确认
    showLogoutConfirm() {
      common_vendor.index.showModal({
        title: "退出登录",
        content: "确定要退出登录吗？",
        confirmText: "退出",
        confirmColor: "#e74c3c",
        success: (res) => {
          if (res.confirm) {
            this.handleLogout();
          }
        }
      });
    },
    // 处理退出登录
    handleLogout() {
      common_vendor.index.removeStorageSync("token");
      common_vendor.index.removeStorageSync("user_avatar");
      common_vendor.index.showToast({
        title: "已退出登录",
        icon: "success",
        duration: 1500
      });
      setTimeout(() => {
        common_vendor.index.reLaunch({
          url: "/pages/login/login"
        });
      }, 1500);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return common_vendor.e({
    a: $data.userInfo.avatar || "/static/default-avatar.png",
    b: common_vendor.o((...args) => $options.chooseAvatar && $options.chooseAvatar(...args)),
    c: common_vendor.t($data.userInfo.realName || $data.userInfo.username),
    d: common_vendor.t($options.getRoleText($data.userInfo.roleId)),
    e: common_vendor.t($data.userInfo.username),
    f: common_vendor.o((...args) => $options.startEdit && $options.startEdit(...args)),
    g: common_vendor.t($data.userInfo.realName || "未设置"),
    h: common_vendor.o((...args) => $options.startEdit && $options.startEdit(...args)),
    i: common_vendor.t($data.userInfo.phone || "未设置"),
    j: common_vendor.o((...args) => $options.startEdit && $options.startEdit(...args)),
    k: common_vendor.o(($event) => $data.showPasswordDialog = true),
    l: common_vendor.o((...args) => $options.showAbout && $options.showAbout(...args)),
    m: common_vendor.o((...args) => $options.showHelp && $options.showHelp(...args)),
    n: common_vendor.o((...args) => $options.showLogoutConfirm && $options.showLogoutConfirm(...args)),
    o: $data.showEditDialog
  }, $data.showEditDialog ? common_vendor.e({
    p: common_vendor.o((...args) => $options.closeEditDialog && $options.closeEditDialog(...args)),
    q: $data.editForm.username,
    r: common_vendor.o(($event) => $data.editForm.username = $event.detail.value),
    s: $data.formErrors.username
  }, $data.formErrors.username ? {
    t: common_vendor.t($data.formErrors.username)
  } : {}, {
    v: $data.editForm.realName,
    w: common_vendor.o(($event) => $data.editForm.realName = $event.detail.value),
    x: $data.editForm.phone,
    y: common_vendor.o(($event) => $data.editForm.phone = $event.detail.value),
    z: $data.formErrors.phone
  }, $data.formErrors.phone ? {
    A: common_vendor.t($data.formErrors.phone)
  } : {}, {
    B: common_vendor.o((...args) => $options.closeEditDialog && $options.closeEditDialog(...args)),
    C: common_vendor.o((...args) => $options.submitEdit && $options.submitEdit(...args)),
    D: common_vendor.o(() => {
    }),
    E: common_vendor.o((...args) => $options.closeEditDialog && $options.closeEditDialog(...args))
  }) : {}, {
    F: $data.showPasswordDialog
  }, $data.showPasswordDialog ? common_vendor.e({
    G: common_vendor.o((...args) => $options.closePasswordDialog && $options.closePasswordDialog(...args)),
    H: $data.passwordForm.oldPassword,
    I: common_vendor.o(($event) => $data.passwordForm.oldPassword = $event.detail.value),
    J: $data.passwordErrors.oldPassword
  }, $data.passwordErrors.oldPassword ? {
    K: common_vendor.t($data.passwordErrors.oldPassword)
  } : {}, {
    L: $data.passwordForm.newPassword,
    M: common_vendor.o(($event) => $data.passwordForm.newPassword = $event.detail.value),
    N: $data.passwordErrors.newPassword
  }, $data.passwordErrors.newPassword ? {
    O: common_vendor.t($data.passwordErrors.newPassword)
  } : {}, {
    P: $data.passwordForm.confirmPassword,
    Q: common_vendor.o(($event) => $data.passwordForm.confirmPassword = $event.detail.value),
    R: $data.passwordErrors.confirmPassword
  }, $data.passwordErrors.confirmPassword ? {
    S: common_vendor.t($data.passwordErrors.confirmPassword)
  } : {}, {
    T: common_vendor.o((...args) => $options.closePasswordDialog && $options.closePasswordDialog(...args)),
    U: common_vendor.o((...args) => $options.submitPassword && $options.submitPassword(...args)),
    V: common_vendor.o(() => {
    }),
    W: common_vendor.o((...args) => $options.closePasswordDialog && $options.closePasswordDialog(...args))
  }) : {});
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/profile/index.js.map
