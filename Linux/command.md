## Linux命令

### 说明

- Linux下文件有三个重要的变动时间

```
mtime: 文件内容变更时更新
ctime: 文件状态变更时更新
atime: 当文件的内容被取用时更新
查看方式：ls -l --time=atime XiaoXingController.scala 
```

- 文件权限：rwx->421
- ugo: 用户、分组、拥有者

### 文件夹以及文件操作

- . 当前目录 
- .. 上级目录
- cd 切换目录
- mkdir 创建文件夹
- rmdir 删除空文件夹 -p 上层空目录一起删除
- pwd 当前所在路径
- $PATH 环境变量
- ls 查看文件或目录

```
-a: 所有文件，包括隐藏文件
-l: 长数据串，包括文件大小、权限
-r: 按照文件名按照从小到大排序
-R: 将目录下的所有子目录都列举出来
-S: 以文件容量大小排序
-t: 依据时间排序
```

- cp -[adfilprsu] source destination 复制文件

```
-a: 复制文件所有特性
-r: 递归复制，用于复制目录
-p: 文件属性一起复制
-i: 若目标文件已经存在，覆盖时会确认 
```

- rm -[fir] dir/file 删除文件或目录

```
-f: 强制
-i: 互动
-r: 递归
```

- mv -[fiu] source destination 移动文件
- mv source1 source2 …… destination(目录)

```
-f: 强制
-i: 询问是否覆盖
-u: 若目标已经存在，源文件比较新才会更新
```

- basename fullPath 取得文件名
- dirname fullPath 取得目录名
- cat [-AbEnTv] filename

```
-A: 可列出一些特殊字符
-b: 列出行号，非空白的行
-n: 打印行号,包括空白行
```

- tac 反向列举 与cat相反
- more filename

```
空格：向下翻一页
Enter: 向下滚动一行
/String: 向下查询String 查看下一个搜索结果按n
:f: 立即显示出文件名以及目前显示的行数
q: 退出
b或ctrl+b: 往回翻页
```

- less fileName

```
空格：向下翻页
PageDown:向下翻页
PageUp:向上翻页
/String:向下查询字符串
?字符串:向上查询字符串
n:重复查询
N:反向重发前一个查询
q:退出
```

- head/tail -number filename 查看文件行数
- touch -[acdmt] filename

```
-a: 仅修改访问时间
-c: 修改文件时间，不存在就创建
-d: 修改到指定日期 --date="日期或时间"
-m: 仅修改mtime
-t: 同d
```

- umask -s 查看用户新建的文件的默认权限
- chattr/lsattr 文件隐藏属性（TODO）
- file filename 查看文件类型（ascii、binary等）
- which -a command 查询可执行目录(例如：which ifconfig)
- whereis -[bmsu] 文件或目录 查询目标在哪里，实际是走数据库所以快实际并没有走硬盘

```
b: 只找二进制格式的文件
m: 只找在说明文件manual路径下的文件
s: 只找source源文件
u: 查找非上面三种的特殊文件
```

- find [PATH] [option] [action]

```
-mtime （+/-/无）day :查询多少天内被修改的文件
-user name: 查找属于name用户的文件
-nouser: 查找不属于任何人的文件
-name filename 找出文件名为filename的文件
-type typeName 找出文件类型为typename的文件
-size (+/-)SIZE 找出文件大小大于/小于SIZE的文件
-perm （+/-/无）mode 找出文件权限（包含任意/必须全部包含/等于）mode的文件
```

## vi快捷键

### 一般模式下

#### 光标移动

- 上下左右(hjkl)：光标移动一个字符
- ctrl+f : 向下翻页(常用)
- ctrl+b : 向上翻页(常用)
- ctrl+d : 向下移动半页
- ctrl+u : 向上移动半页
- n+空格 : 光标向右移动n个字符
- 0或【Home】: 移动到行首(常用)
- $或【End】: 移动到行位(常用)
- H : 当前屏第一行第一个字符
- M : 当前屏幕中央一行的第一个字符
- L : 当前屏幕的最后一样的第一个字符
- G : 移到文件的最后一行(常用)
- nG : 多少行
- :set nu : 显示行号
- gg : 移动到文件的第一行 	(常用)
- n+Enter : 向下移动多少行(常用)

#### 查找与替换

- /word : 向下查找(常用)
- ?word : 向上查找
- n : 下一个
- N : 反向查找前一个
- :n1,n2s/word1/word2/g 在n1与n2行之间查找word1,并将其替换成word2(常用)
- :1,$s/word1/word2/g 从第一行到最后一行查找word1字符串，替换成word2(常用)
- :1,$s/word1/word2/gc 从第一行到最后一行查找word1,替换成word2,需要确认(常用)

#### 删除复制粘贴

- x/X : 向后/前删除一个字符(常用)
- nx : 连续删除n个字符
- dd : 删除光标所在的一行(常用)
- ndd : 删除光标向下的n行(常用)
- d1G : 删除光标到第一行的数据
- dG : 删除光标所在行到最后一行的数据
- d$ : 删除光标所在到行尾
- d0 : 删除光标到行首的字符
- yy : 复制光标所在的一行(常用)
- nyy : 复制n行（向下）(常用)
- y1G : 复制光标到第一行
- yG : 复制光标到最后一行
- y0 : 复制光标到行首字符
- y$ : 复制光标到行尾字符
- pP : 将已复制的数据在光标下一行粘贴，P为上一行(常用)
- J : 合并光标所在行以及下一行
- c : 重复删除多个数据，例如向下删除10行，【10cj】
- u : 复制前一个操作(常用)
- ctrl + r : 重做上一个操作(常用)

### 编辑模式

- i I : 进入插入模式（常用）
- a A : 光标所在下一个字符插入（a），从行尾开始插入（A）
- o O : 光标下一行插入新的一行（o）,光标所在行的上一行插入一新行（O）
- r R : 进入替换模式 只会替换光标所在的那一个字符一次（r）,会一直替换光标所在的文字知道Esc位止
- Esc : 退出编辑模式

### 一般模式切换到编辑模式可以使用的按钮

- :w : 将编辑数据写入硬盘
- :w! : 只读文件强制写入
- :q : 退出vi
- :q! : 退出并不保存
- :wq : 保存退出
- ZZ : 为修改则不保存，否则保存退出
- :w[filename] : 将数据保存到另一个文件
- :r[filename] : 读入另一个文件，内容插入到光标所在行后面
- :n1,n2 w[filename] : n1到n2的内容保存成filename
- :! command : 暂时离开vi,查看输出文件
- :set nu : 显示行号
- :set nonu : 取消行号