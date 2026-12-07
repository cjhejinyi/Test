# 项目约定（所有 Agent 必读）
- 后端 springboot 4.2.0，数据库使用Mariadb，数据库登录用户名：root，密码：123456，ORM使用mybatis-plus
- 前端 Vue3.0 + TypeScript + Vite，组件命名 PascalCase
- 任何接口变更必须先改 docs/contract.md 再改代码
- 每个任务独立分支，禁止直接提交到 master
- 完成后必须写明：改了哪些文件、跑了哪些测试、遗留什么