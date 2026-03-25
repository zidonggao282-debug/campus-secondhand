# VSCode 启动指南

## 📦 必需的VSCode插件

### 后端开发
1. **Extension Pack for Java** (微软官方)
   - 包含: Java语言支持、调试、Maven、测试等
2. **Spring Boot Extension Pack**
   - Spring Boot开发工具

### 前端开发
3. **Vue - Official** (Vue Language Features)
4. **ESLint**
5. **Prettier**

### 安装方法
按 `Ctrl+Shift+X` 打开扩展面板，搜索并安装上述插件。

---

## 🚀 启动方式

### 方式1：使用任务启动（推荐）

1. 按 `Ctrl+Shift+P` 打开命令面板
2. 输入 `Tasks: Run Task`
3. 选择：
   - **同时启动前后端** - 一键启动全部
   - **启动后端** - 只启动Spring Boot
   - **启动前端** - 只启动Vue

### 方式2：使用调试启动后端

1. 打开 `src/main/java/com/example/springboot/SpringbootApplication.java`
2. 按 `F5` 或点击左侧调试图标
3. 选择 "启动后端 Spring Boot"
4. 可以打断点调试

### 方式3：使用终端启动

#### 启动后端
```bash
# 在项目根目录
mvn spring-boot:run
```

#### 启动前端
```bash
# 在vue目录
cd vue
npm run dev
```

---

## 📁 在VSCode中打开项目

### 方法1：直接打开
```
文件 -> 打开文件夹 -> 选择 "源码-二手交易平台(3+3)"
```

### 方法2：命令行打开
```bash
cd "D:\OneDrive\桌面\毕设\源码-二手交易平台(3+3)"
code .
```

---

## 🔧 配置说明

### 已创建的配置文件

1. **`.vscode/launch.json`** - 调试配置
   - 配置了Spring Boot启动
   - 支持断点调试

2. **`.vscode/tasks.json`** - 任务配置
   - 启动前端
   - 启动后端
   - 同时启动前后端

---

## 🐛 调试技巧

### 后端调试
1. 在Java代码中点击行号左侧设置断点（红点）
2. 按 `F5` 启动调试
3. 访问对应接口触发断点
4. 使用调试工具栏：
   - `F10` - 单步跳过
   - `F11` - 单步进入
   - `Shift+F11` - 跳出
   - `F5` - 继续

### 前端调试
1. 在浏览器中按 `F12` 打开开发者工具
2. 在 Sources 标签中找到Vue文件
3. 设置断点调试

---

## 📝 常用快捷键

### 通用
- `Ctrl+Shift+P` - 命令面板
- `Ctrl+P` - 快速打开文件
- `Ctrl+Shift+F` - 全局搜索
- `Ctrl+B` - 切换侧边栏

### Java开发
- `F5` - 启动调试
- `Shift+F5` - 停止调试
- `F12` - 跳转到定义
- `Alt+Shift+F` - 格式化代码

### Vue开发
- `Ctrl+Space` - 代码提示
- `Alt+Shift+F` - 格式化代码

---

## ⚙️ 项目配置

### 后端配置
- 配置文件: `src/main/resources/application.yaml`
- 端口: 9090
- 数据库: MySQL (pro_secondhand)

### 前端配置
- 配置文件: `vue/vite.config.js`
- 端口: 5173
- 代理配置: 已配置到后端9090端口

---

## 🔄 热重载

### 后端热重载
Spring Boot DevTools已包含，修改代码后自动重启。

### 前端热重载
Vite自动支持，保存文件后浏览器自动刷新。

---

## 📊 查看日志

### 在VSCode终端查看
1. 按 `Ctrl+` ` 打开终端
2. 后端日志会在运行任务的终端显示
3. 前端日志会在另一个终端显示

### 输出面板
- `Ctrl+Shift+U` 打开输出面板
- 选择对应的输出源查看日志

---

## 🛑 停止服务

### 方法1：在终端中
- 按 `Ctrl+C` 停止当前运行的服务

### 方法2：在调试面板
- 点击红色方块停止按钮

### 方法3：关闭终端
- 直接关闭运行服务的终端窗口

---

## 💡 提示

1. **首次启动**: 确保已运行 `mvn clean install` 和 `npm install`
2. **端口占用**: 如果端口被占用，修改配置文件中的端口号
3. **数据库**: 确保MySQL服务已启动
4. **编码问题**: VSCode设置中搜索 `files.encoding`，设置为 `utf8`

---

## 🎯 推荐工作流

1. 打开VSCode
2. 按 `Ctrl+Shift+P` -> `Tasks: Run Task` -> `同时启动前后端`
3. 等待启动完成（约10-20秒）
4. 浏览器访问 http://localhost:5173
5. 开始开发和调试

---

**现在你可以在VSCode中愉快地开发了！** 🎉
