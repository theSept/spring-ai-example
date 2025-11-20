## 学习 SpringAI 基础使用
* SpringAI 官网：https://docs.spring.io/spring-ai/reference/index.html
* zhiPuAI： https://bigmodel.cn/usercenter/proj-mgmt/apikeys
* zhiPu开发文档：https://docs.bigmodel.cn/cn/guide/start/model-overview


### 准备
> 需在项目根目录下创建`.env.properties`文件配置api key，需要去对应大模型平台拿到api key。
```properties
# .env.properties
DEEPSEEK_API_KEY=sk-xxxxxxxxxxxxxxxxxxxxxxxx
ZHIPUAI_API_KEY=xxxxxxxxxxxxxxxxxxx
```
在各模块中的`application.yaml`文件中已导入环境变量配置文件
```yaml
spring:
  config:
    import: optional:file:.env.properties # 导入环境变量参数进入spring中
```

### END。。