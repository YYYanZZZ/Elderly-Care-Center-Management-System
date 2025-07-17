const BASE_URL = 'http://localhost:8000'; // 修正端口格式

export function loginApi(data) {
  return new Promise((resolve, reject) => {
    uni.request({
      url: BASE_URL + '/userservice/login',
      method: 'POST',
      data: `loginName=${encodeURIComponent(data.loginName)}&password=${encodeURIComponent(data.password)}&role=${encodeURIComponent(data.role)}`,
      header: {
        'Content-Type': 'application/x-www-form-urlencoded'
      },
      success: (res) => resolve([null, res]),
      fail: (err) => resolve([err, null])
    });
  });
}

export const registerApi = (data) => {
  return uni.request({
    url: `${BASE_URL}/userservice/adduser`,
    method: 'POST',
    data,
    header: {
      'Content-Type': 'application/json'
    }
  });
};

export const getRolesApi = () => {
  return uni.request({
    url: `${BASE_URL}/userservice/roles`,
    method: 'GET'
  });
}; 