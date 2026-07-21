const baseUrl = "http://localhost:8080";

const request = (options) => {
  return new Promise((resolve) => {
    console.log("【模拟请求】", options.url);

    // 直接返回模拟数据，不访问后端
    if (options.url === "/user/login") {
      resolve({
        code: 200,
        data: { userId: 1, openid: "wx123456" }
      });
    } else if (options.url === "/clock/status") {
      resolve({ code: 200, data: false });
    } else if (options.url === "/clock/in") {
      resolve({ code: 200, data: "打卡成功" });
    } else {
      resolve({ code: 200, data: null });
    }
  });
};

module.exports = { request };