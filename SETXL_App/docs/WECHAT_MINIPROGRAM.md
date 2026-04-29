# 微信小程序部署指南

## 微信小程序是什么？

微信小程序就是你在微信里打开的那个"小程序"，和网页版不一样，需要单独打包。

---

## 变成微信小程序的两种方式

### 方式一：用HBuilderX发行（推荐，最简单）

#### 第1步：下载安装HBuilderX

下载地址：https://www.dcloud.io/hbuilderx.html

下载 **正式版** - Windows 64位

#### 第2步：用HBuilderX打开前端项目

1. 打开HBuilderX
2. 文件 → 打开目录
3. 选择 `D:\schulte-project\schulte-table\frontend`

#### 第3步：配置小程序AppID

打开 `src/manifest.json`，修改为你的小程序ID：

```json
{
  "mp-weixin": {
    "appid": "你的小程序AppID",
    "setting": {
      "urlCheck": false
    }
  }
}
```

**没有AppID怎么办？**
- 去微信公众平台注册：https://mp.weixin.qq.com/
- 注册成功后，在"开发管理" → "开发设置"里能看到AppID

#### 第4步：下载微信开发者工具

下载地址：https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html

安装后打开，扫码登录。

#### 第5步：在HBuilderX中发行

1. 在HBuilderX中，点击菜单 **发行** → **发行小程序到微信开发者工具**
2. 等待编译完成
3. 微信开发者工具会自动打开

#### 第6步：在微信开发者工具中上传

1. 在微信开发者工具中，点击 **上传**
2. 填写版本号和备注
3. 点击上传

#### 第7步：提交审核

1. 登录微信公众平台：https://mp.weixin.qq.com/
2. 进入 **管理** → **版本管理**
3. 找到刚上传的版本，点击 **提交审核**
4. 等待微信审核（一般1-3天）

#### 第8步：发布上线

审核通过后，在版本管理页面点击 **发布**，小程序就上线了！

---

## 方式二：不用HBuilderX（用命令行）

如果不想用HBuilderX，可以用命令行：

#### 第1步：安装uni-app CLI

```powershell
npm install -g @vue/cli-service-global
```

#### 第2步：安装微信开发者工具构建工具

在微信开发者工具中，点击 **设置** → **通用设置** → **调试器设置**，勾选"使用增强版调试器"

#### 第3步：手动编译

```powershell
cd frontend

# 安装依赖
npm install

# 编译为微信小程序
npxuni build --watch false --platform mp-weixin
```

编译后的代码在 `frontend/dist/build/mp-weixin`

用微信开发者工具打开这个文件夹即可。

---

## 小程序和网页版的区别

| 对比 | 网页版 | 微信小程序 |
|------|--------|------------|
| 访问方式 | 浏览器打开 | 微信里搜索 |
| 分享 | 链接 | 微信分享卡片 |
| 推送消息 | 无 | 微信服务通知 |
| 审核 | 无需审核 | 需要审核 |
| 部署 | Docker/Nginx | 微信服务器 |

---

## 小程序需要后端吗？

**需要！** 不管是网页版还是小程序，都需要后端API。

你的后端已经部署在Docker里了，小程序只需要调用 `http://你的服务器IP:8080/api` 即可。

---

## 常见问题

### Q: 小程序里怎么连接后端？

修改前端API地址为你的服务器地址：

打开 `src/api/user.js`，修改：

```javascript
const BASE_URL = 'http://你的服务器IP:8080/api'
```

**注意：** 
- 开发时可以用本地地址：`http://localhost:8080/api`
- 上线时需要改成服务器地址

### Q: 域名需要配置吗？

是的！微信小程序只能访问已备案的域名。

1. 购买域名并备案
2. 在后端服务器配置SSL（HTTPS）
3. 在微信公众平台 → 开发管理 → 开发设置 → 服务器域名 添加域名

### Q: 不想买域名怎么办？

可以使用 **微信小程序云开发**，不需要自己部署后端。

---

## 总结

要做成微信小程序：
1. 去微信公众平台注册小程序
2. 下载HBuilderX
3. 用HBuilderX打开前端项目
4. 配置小程序AppID
5. 点击"发行小程序到微信开发者工具"
6. 在微信开发者工具中上传
7. 提交审核

有不懂的随时问我！
