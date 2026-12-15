/*
 * 为什么要这个空壳类：
 * 阅读器（:reader）和 Anki（:anki）都用 androidx 的 FileProvider，但两者各有各的 authorities。
 * 清单合并时同一个组件名（androidx.core.content.FileProvider）带两个不同 authorities 会直接报错，
 * 所以 Anki 这边用一个子类顶上，组件名不同即可共存，authority 保持 xxx.apkgfileprovider 不变，
 * 业务代码里 FileProvider.getUriForFile(...) 的调用不用改。
 */
package com.ichi2.anki.provider

class ApkgFileProvider : androidx.core.content.FileProvider()
