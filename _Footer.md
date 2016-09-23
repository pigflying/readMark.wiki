# 紧急保护模式

## 问题

- 开启之后如何暂时终止发送消息给app?
- 开启之后如何暂时终止收入订单等其他信息的展示？
- 开启之后或许会有大量的消息暂存、重复推送等，如何处理？
- 关闭之后如何推送所有缓存的消息到医生？
- 开启之后，推给app的数据为空，或者不推送，避免app崩溃？

## 所有涉及到的点

### 禁掉消息、好友、患者、科室数据的推送

> notifyRemote判断stanza的name, 消息不需要存到stanza队列

```
departCrew
departInfo
friendMessage
groupChatMessage
message
departMessage
friends
groupChats
groupChatParticipant
groupParticipants
patientV2
patientV3
patient
departPatient
departPatient2
departPatient3
doctor
groupChat
friend
taskBar
group
phoneConsult
departPhoneConsult
supports
support
xiaoxingMessage
```

> 不推送缓存消息队列里面的消息（医生设置进去紧急状态时）
> 第一次socket连接时，since大于0时，socket连接时也需要判断，如果开启了紧急模式，不推送指定内容

### banner、首页八宫格的过滤

> banner：只推送默认的UTD bannner
> 八宫格：不推送顾问

### Query类的处理

> 以下stanza的query的query需要过滤掉

```
message
departMessage
friendMessage
groupChatMessage
support
appInfo
settlementAccount
settlementInfo
depart
doctorBase
service
patients
groupChats
friends
worksite(关于收入、订单部分)
groupChatMember
recommendFriends
departCrew
doctorInfo
```

### Api、web处理

> 可以延后处理，大多数情况，应该是后台推送屏蔽之后，app就没有入口了

## 具体实现

> 定义一个Util

- 封装医生的紧急状态的处理

> redis缓存医生的紧急状态

## QA

- 职业站中的杏仁门诊需要么？
- 【我】中的收入和订单是写死在app中的，后台无法控制
