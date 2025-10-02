# 说明（Description ）
<p>基于javafx实现的截图工具，使用快捷键Alt+X开始截图。</p>
<p>A screenshot tool implemented based on javafx. Start taking screenshots by pressing the shortcut key Alt+X.</p>

## 运行环境
jni、反射等调用需要用json配置调用过程涉及到的类和方法

参考：https://graalvm.java.net.cn/latest/reference-manual/native-image/metadata/AutomaticMetadataCollection/

gluonfx插件可更便捷的启动和打包javafx程序

参考：https://docs.gluonhq.com/#_goals

但因为引入了jwt，gluonfx就很难实现直接编译为exe，目前选择使用javapackage打包整个jre来形成exe

报错Error: Resource pattern "javafx.graphics:\Qglass.dll\E"s specifies unknown module javafx.graphics时，
删除runagent生成的json文件，重写运行生成。
