# Go `strings` 套件介紹

> 以 Go 1.26 為準。`strings` 是 Go 標準庫中處理 **UTF-8 字串** 的套件（package），不是物件；
> 它提供一堆「套件層級函式」，外加三個型別 `Builder`、`Reader`、`Replacer`，這三個型別才有「方法」。

```go
import "strings"
```

---

## 目錄

1. [基本觀念](#基本觀念)
2. [比較與相等](#1-比較與相等)
3. [包含判斷](#2-包含判斷)
4. [前綴 / 後綴](#3-前綴--後綴)
5. [搜尋位置 Index 系列](#4-搜尋位置-index-系列)
6. [計數](#5-計數)
7. [切割 Split / Fields / Cut](#6-切割-split--fields--cut)
8. [迭代器版本 Seq 系列（Go 1.24+）](#7-迭代器版本-seq-系列go-124)
9. [合併與重複](#8-合併與重複)
10. [取代與映射](#9-取代與映射)
11. [大小寫轉換](#10-大小寫轉換)
12. [去除字元 Trim 系列](#11-去除字元-trim-系列)
13. [其他](#12-其他)
14. [型別 `Builder`](#13-型別-builder)
15. [型別 `Reader`](#14-型別-reader)
16. [型別 `Replacer`](#15-型別-replacer)
17. [速查表](#速查表)

---

## 基本觀念

- Go 的 `string` 是 **不可變（immutable）** 的 byte 序列，內容通常是 UTF-8。
- 所有 `strings` 函式都 **回傳新字串**，不會修改原字串。
- 回傳的「索引」都是 **byte 索引**，不是字元（rune）索引。中文一個字佔 3 bytes。
- 找不到時，Index 系列回傳 `-1`。

```go
s := "Hello, 世界"
fmt.Println(len(s))                    // 13（byte 數）
fmt.Println(utf8.RuneCountInString(s)) // 9（字元數）
```

---

## 1. 比較與相等

### `Compare(a, b string) int`
字典序比較。`a < b` 回傳 `-1`，相等回傳 `0`，`a > b` 回傳 `1`。
官方建議直接用 `==`、`<`、`>` 運算子，比較清楚也比較快；`Compare` 主要用於需要三向比較的場合（例如 `slices.SortFunc`）。

```go
strings.Compare("a", "b") // -1
strings.Compare("b", "b") // 0
strings.Compare("c", "b") // 1
```

### `EqualFold(s, t string) bool`
**不分大小寫** 比較兩字串是否相等（使用 Unicode case folding）。

```go
strings.EqualFold("Go", "GO") // true
```

---

## 2. 包含判斷

### `Contains(s, substr string) bool`
`s` 是否包含子字串 `substr`。空字串永遠被包含。

```go
strings.Contains("seafood", "foo") // true
strings.Contains("seafood", "")    // true
```

### `ContainsAny(s, chars string) bool`
`s` 是否包含 `chars` 裡 **任一個字元**。`chars` 為空時回傳 `false`。

```go
strings.ContainsAny("failure", "ui") // true
strings.ContainsAny("foo", "")       // false
```

### `ContainsRune(s string, r rune) bool`
`s` 是否包含某個 rune。

```go
strings.ContainsRune("abc", 'b') // true
```

### `ContainsFunc(s string, f func(rune) bool) bool`
`s` 中是否有任一字元讓 `f` 回傳 `true`。

```go
strings.ContainsFunc("abc123", unicode.IsDigit) // true
```

---

## 3. 前綴 / 後綴

### `HasPrefix(s, prefix string) bool`
是否以 `prefix` 開頭。

### `HasSuffix(s, suffix string) bool`
是否以 `suffix` 結尾。

```go
strings.HasPrefix("golang", "go")   // true
strings.HasSuffix("main.go", ".go") // true
```

> 如果判斷完還要「把前後綴去掉」，請用下面的 `CutPrefix` / `CutSuffix` 或 `TrimPrefix` / `TrimSuffix`。

---

## 4. 搜尋位置 Index 系列

全部回傳 **byte 索引**，找不到回傳 `-1`。

| 函式 | 說明 |
|------|------|
| `Index(s, substr string) int` | `substr` **第一次**出現的位置 |
| `LastIndex(s, substr string) int` | `substr` **最後一次**出現的位置 |
| `IndexByte(s string, c byte) int` | 第一個 byte `c` 的位置 |
| `LastIndexByte(s string, c byte) int` | 最後一個 byte `c` 的位置 |
| `IndexRune(s string, r rune) int` | 第一個 rune `r` 的位置 |
| `IndexAny(s, chars string) int` | `chars` 中**任一字元**第一次出現的位置 |
| `LastIndexAny(s, chars string) int` | `chars` 中**任一字元**最後一次出現的位置 |
| `IndexFunc(s string, f func(rune) bool) int` | 第一個讓 `f` 為 true 的字元位置 |
| `LastIndexFunc(s string, f func(rune) bool) int` | 最後一個讓 `f` 為 true 的字元位置 |

> 注意：沒有 `LastIndexRune`，可以用 `LastIndex(s, string(r))` 代替。

```go
strings.Index("chicken", "ken")            // 4
strings.Index("chicken", "dmr")            // -1
strings.LastIndex("go gopher", "go")       // 3
strings.IndexByte("golang", 'l')           // 2
strings.LastIndexByte("hello", 'l')        // 3
strings.IndexRune("chicken", 'k')          // 4
strings.IndexAny("golang", "xyzn")         // 4
strings.LastIndexAny("go gopher", "rodent") // 8

isHan := func(r rune) bool { return unicode.Is(unicode.Han, r) }
strings.IndexFunc("Hello, 世界", isHan)      // 7（"Hello, " 佔 7 bytes）
strings.LastIndexFunc("go 123", unicode.IsNumber) // 5
```

---

## 5. 計數

### `Count(s, substr string) int`
計算 `substr` **不重疊** 出現的次數。
特例：`substr` 為空字串時，回傳 `s` 的字元數（rune 數）+ 1。

```go
strings.Count("cheese", "e") // 3
strings.Count("five", "")    // 5（4 個字元 + 1）
```

---

## 6. 切割 Split / Fields / Cut

### `Split(s, sep string) []string`
依 `sep` 切開，**不保留** 分隔符。

- `sep` 為空字串：切成每個 UTF-8 字元。
- `s` 為空字串、`sep` 非空：回傳 `[""]`（長度 1，不是空 slice！）

```go
strings.Split("a,b,c", ",")   // ["a" "b" "c"]
strings.Split("abc", "")      // ["a" "b" "c"]
strings.Split("", ",")        // [""]
strings.Split("a,b,", ",")    // ["a" "b" ""]
```

### `SplitN(s, sep string, n int) []string`
最多切成 `n` 段：

- `n > 0`：最多 `n` 段，最後一段包含剩下的全部。
- `n == 0`：回傳 `nil`。
- `n < 0`：全部切開（等同 `Split`）。

```go
strings.SplitN("a,b,c,d", ",", 2)  // ["a" "b,c,d"]
strings.SplitN("a,b,c,d", ",", 0)  // []（nil）
strings.SplitN("a,b,c,d", ",", -1) // ["a" "b" "c" "d"]
```

### `SplitAfter(s, sep string) []string`
和 `Split` 一樣，但 **保留** 分隔符在每段結尾。

```go
strings.SplitAfter("a,b,c", ",") // ["a," "b," "c"]
```

### `SplitAfterN(s, sep string, n int) []string`
`SplitAfter` 的限制段數版本，`n` 規則同 `SplitN`。

```go
strings.SplitAfterN("a,b,c,d", ",", 2) // ["a," "b,c,d"]
```

### `Fields(s string) []string`
依 **連續空白**（`unicode.IsSpace`：空格、tab、換行……）切開，自動忽略頭尾與多餘空白。全空白時回傳空 slice。

```go
strings.Fields("  foo bar  baz   ") // ["foo" "bar" "baz"]
```

### `FieldsFunc(s string, f func(rune) bool) []string`
自訂「什麼字元算分隔符」：`f(c)` 為 `true` 的連續字元會被當成分隔。

```go
f := func(c rune) bool { return !unicode.IsLetter(c) && !unicode.IsNumber(c) }
strings.FieldsFunc("  foo1;bar2,baz3...", f) // ["foo1" "bar2" "baz3"]
```

### `Cut(s, sep string) (before, after string, found bool)`（Go 1.18+）
在 **第一個** `sep` 處切成兩半。找不到時 `before = s, after = "", found = false`。
非常適合解析 `key=value` 之類的格式。

```go
strings.Cut("Gopher", "ph")     // "Go", "er", true
strings.Cut("Gopher", "Badger") // "Gopher", "", false

k, v, ok := strings.Cut("name=davy", "=") // "name", "davy", true
```

### `CutPrefix(s, prefix string) (after string, found bool)`（Go 1.20+）
如果 `s` 以 `prefix` 開頭，回傳去掉前綴後的字串與 `true`；否則回傳原字串與 `false`。

```go
strings.CutPrefix("Gopher", "Go") // "pher", true
strings.CutPrefix("Gopher", "ph") // "Gopher", false
```

### `CutSuffix(s, suffix string) (before string, found bool)`（Go 1.20+）
同上，處理後綴。

```go
strings.CutSuffix("main.go", ".go") // "main", true
```

---

## 7. 迭代器版本 Seq 系列（Go 1.24+）

回傳 `iter.Seq[string]`，搭配 `for range` 使用。好處是 **不會一次建立整個 slice**，處理大字串時省記憶體。

| 函式 | 對應的 slice 版本 |
|------|------|
| `SplitSeq(s, sep string) iter.Seq[string]` | `Split` |
| `SplitAfterSeq(s, sep string) iter.Seq[string]` | `SplitAfter` |
| `FieldsSeq(s string) iter.Seq[string]` | `Fields` |
| `FieldsFuncSeq(s string, f func(rune) bool) iter.Seq[string]` | `FieldsFunc` |
| `Lines(s string) iter.Seq[string]` | 依換行切，**每行保留結尾的 `\n`** |

```go
for part := range strings.SplitSeq("a,b,c", ",") {
    fmt.Println(part) // a / b / c
}

for w := range strings.FieldsSeq("  hello   go  ") {
    fmt.Println(w) // hello / go
}

for line := range strings.Lines("a\nb\nc") {
    fmt.Printf("%q ", line) // "a\n" "b\n" "c"
}
```

---

## 8. 合併與重複

### `Join(elems []string, sep string) string`
用 `sep` 把字串 slice 串起來。

```go
strings.Join([]string{"foo", "bar", "baz"}, ", ") // "foo, bar, baz"
```

### `Repeat(s string, count int) string`
把 `s` 重複 `count` 次。`count` 為負數會 panic。

```go
strings.Repeat("na", 2)  // "nana"
strings.Repeat("-", 10)  // "----------"
```

---

## 9. 取代與映射

### `Replace(s, old, new string, n int) string`
把前 `n` 個 `old` 換成 `new`；`n < 0` 表示全部替換。
若 `old` 為空字串，會在字串開頭及每個 UTF-8 字元之後插入 `new`。

```go
strings.Replace("oink oink oink", "k", "ky", 2)      // "oinky oinky oink"
strings.Replace("oink oink oink", "oink", "moo", -1) // "moo moo moo"
```

### `ReplaceAll(s, old, new string) string`
等同 `Replace(s, old, new, -1)`。

```go
strings.ReplaceAll("oink oink oink", "oink", "moo") // "moo moo moo"
```

### `Map(mapping func(rune) rune, s string) string`
對每個字元套用 `mapping`，回傳新字串。若 `mapping` 回傳 **負數**，該字元會被刪除。

```go
// 把 a 換成 A，並刪除所有數字
f := func(r rune) rune {
    if r == 'a' {
        return 'A'
    }
    if unicode.IsDigit(r) {
        return -1
    }
    return r
}
strings.Map(f, "banana123") // "bAnAnA"
```

---

## 10. 大小寫轉換

| 函式 | 說明 |
|------|------|
| `ToUpper(s string) string` | 全部轉大寫 |
| `ToLower(s string) string` | 全部轉小寫 |
| `ToTitle(s string) string` | 全部轉成 Unicode **title case**（對英文來說等於大寫） |
| `ToUpperSpecial(c unicode.SpecialCase, s string) string` | 依特定語系規則轉大寫 |
| `ToLowerSpecial(c unicode.SpecialCase, s string) string` | 依特定語系規則轉小寫 |
| `ToTitleSpecial(c unicode.SpecialCase, s string) string` | 依特定語系規則轉 title case |
| `Title(s string) string` | **已棄用**：把每個單字字首轉大寫 |

```go
strings.ToUpper("Gopher") // "GOPHER"
strings.ToLower("Gopher") // "gopher"
strings.ToTitle("loud noises") // "LOUD NOISES"

// 土耳其語的 i 大寫是 İ（有點）
strings.ToUpperSpecial(unicode.TurkishCase, "i") // "İ"

strings.Title("hello world") // "Hello World"（Deprecated）
```

> `Title` 已被標記為 Deprecated：它的單字邊界判斷無法正確處理 Unicode 標點。
> 官方建議改用 `golang.org/x/text/cases`：`cases.Title(language.English).String(s)`。

---

## 11. 去除字元 Trim 系列

⚠️ 重點區分：**`Trim/TrimLeft/TrimRight` 的第二個參數是「字元集合」（cutset）**，
而 **`TrimPrefix/TrimSuffix` 的參數是「完整字串」**。這是很常見的坑。

| 函式 | 說明 |
|------|------|
| `TrimSpace(s string) string` | 去掉頭尾所有空白（空格、`\t`、`\n`、`\r`…） |
| `Trim(s, cutset string) string` | 去掉頭尾所有屬於 `cutset` 的字元 |
| `TrimLeft(s, cutset string) string` | 只去開頭 |
| `TrimRight(s, cutset string) string` | 只去結尾 |
| `TrimFunc(s string, f func(rune) bool) string` | 去掉頭尾讓 `f` 為 true 的字元 |
| `TrimLeftFunc(s string, f func(rune) bool) string` | 只去開頭 |
| `TrimRightFunc(s string, f func(rune) bool) string` | 只去結尾 |
| `TrimPrefix(s, prefix string) string` | 若以 `prefix` 開頭就去掉**一次** |
| `TrimSuffix(s, suffix string) string` | 若以 `suffix` 結尾就去掉**一次** |

```go
strings.TrimSpace("\t Hello, Gophers \n ")        // "Hello, Gophers"
strings.Trim("¡¡¡Hello, Gophers!!!", "!¡")         // "Hello, Gophers"
strings.TrimLeft("xxhixx", "x")                    // "hixx"
strings.TrimRight("xxhixx", "x")                   // "xxhi"
strings.TrimFunc("123abc456", unicode.IsDigit)     // "abc"
strings.TrimLeftFunc("123abc456", unicode.IsDigit) // "abc456"
strings.TrimRightFunc("123abc456", unicode.IsDigit)// "123abc"

// cutset vs prefix 的差別
strings.TrimLeft("aabbcc", "ab")   // "cc"   （a、b 都會一直被去掉）
strings.TrimPrefix("aabbcc", "ab") // "aabbcc"（開頭不是 "ab"，不動）
strings.TrimPrefix("abab", "ab")   // "ab"   （只去一次）
strings.TrimSuffix("main.go", ".go") // "main"
```

---

## 12. 其他

### `Clone(s string) string`（Go 1.20+）
複製一份全新記憶體的字串。
用途：當你從一個超大字串切出一小段，並想長期保存時，用 `Clone` 可以讓大字串被 GC 回收。

```go
big := loadHugeText()
small := strings.Clone(big[:10]) // small 不再引用 big 的底層記憶體
```

### `ToValidUTF8(s, replacement string) string`
把 `s` 中 **不合法的 UTF-8 byte 序列** 換成 `replacement`；連續的不合法 byte 只會被換成一個 `replacement`。

```go
strings.ToValidUTF8("a\xff\xfeb", "?") // "a?b"
```

---

## 13. 型別 `Builder`

`strings.Builder` 用來 **高效率地拼接字串**（內部是 `[]byte`，減少重複配置記憶體）。
在迴圈中用 `+=` 串字串會一直產生新字串，效能差；改用 `Builder` 才是正確做法。

- 零值（`var sb strings.Builder`）就能直接用，不需要建構函式。
- **使用後不可複製**（copy 一個非零值的 Builder 會 panic）。要傳遞請用指標。

### 方法

| 方法 | 說明 |
|------|------|
| `(b *Builder) WriteString(s string) (int, error)` | 寫入字串（error 永遠是 nil） |
| `(b *Builder) WriteByte(c byte) error` | 寫入一個 byte |
| `(b *Builder) WriteRune(r rune) (int, error)` | 寫入一個 rune（UTF-8 編碼） |
| `(b *Builder) Write(p []byte) (int, error)` | 寫入 byte slice（實作 `io.Writer`） |
| `(b *Builder) String() string` | 取得目前累積的字串（零複製） |
| `(b *Builder) Len() int` | 目前已寫入的 byte 數 |
| `(b *Builder) Cap() int` | 目前底層緩衝區容量 |
| `(b *Builder) Grow(n int)` | 預先擴充容量，保證至少還能再寫 `n` bytes 不需重新配置 |
| `(b *Builder) Reset()` | 清空內容，回到零值狀態 |

```go
var sb strings.Builder
sb.Grow(32) // 預估大小可減少擴容

for i := 3; i > 0; i-- {
    fmt.Fprintf(&sb, "%d...", i) // Builder 實作 io.Writer，可搭配 fmt.Fprintf
}
sb.WriteString("ignition")
sb.WriteByte('!')
sb.WriteRune('🚀')

fmt.Println(sb.String()) // 3...2...1...ignition!🚀
fmt.Println(sb.Len())    // 25（🚀 佔 4 bytes）
sb.Reset()
fmt.Println(sb.Len())    // 0
```

> LeetCode 實務：需要組回字串的題目（例如反轉單字、壓縮字串），用 `strings.Builder` 取代 `+=`。

---

## 14. 型別 `Reader`

`strings.Reader` 把一個字串包裝成 **可讀取的串流**，實作了
`io.Reader`、`io.ReaderAt`、`io.ByteReader`、`io.ByteScanner`、`io.RuneReader`、`io.RuneScanner`、`io.Seeker`、`io.WriterTo`。
常用於「某個 API 需要 `io.Reader`，但我手上只有字串」的情況。

### 建構函式

#### `NewReader(s string) *Reader`
從字串建立一個 Reader。

### 方法

| 方法 | 說明 |
|------|------|
| `(r *Reader) Read(b []byte) (n int, err error)` | 讀入 `b`，讀完回傳 `io.EOF` |
| `(r *Reader) ReadAt(b []byte, off int64) (n int, err error)` | 從指定位移讀取，**不影響**目前讀取位置 |
| `(r *Reader) ReadByte() (byte, error)` | 讀一個 byte |
| `(r *Reader) UnreadByte() error` | 退回上一個讀過的 byte |
| `(r *Reader) ReadRune() (ch rune, size int, err error)` | 讀一個 UTF-8 字元，`size` 為它佔的 byte 數 |
| `(r *Reader) UnreadRune() error` | 退回上一個 rune（前一個操作必須是 `ReadRune`） |
| `(r *Reader) Seek(offset int64, whence int) (int64, error)` | 移動讀取位置（`io.SeekStart` / `io.SeekCurrent` / `io.SeekEnd`） |
| `(r *Reader) WriteTo(w io.Writer) (n int64, err error)` | 把剩下的內容全部寫到 `w` |
| `(r *Reader) Len() int` | **尚未讀取**的 byte 數 |
| `(r *Reader) Size() int64` | 原始字串總長度（不受讀取影響） |
| `(r *Reader) Reset(s string)` | 換成讀取新的字串 `s`，位置歸零 |

```go
r := strings.NewReader("Hello, 世界")

b, _ := r.ReadByte()
fmt.Printf("%c\n", b)          // H
fmt.Println(r.Len(), r.Size()) // 12 13

r.UnreadByte()                 // 退回 H

buf := make([]byte, 5)
n, _ := r.Read(buf)
fmt.Println(string(buf[:n]))   // Hello

r.Seek(7, io.SeekStart)        // 跳到「世」
ch, size, _ := r.ReadRune()
fmt.Println(string(ch), size)  // 世 3

r.WriteTo(os.Stdout)           // 界

r.Reset("new data")
fmt.Println(r.Len())           // 8

// 常見用法：把字串當成輸入來源
scanner := bufio.NewScanner(strings.NewReader("line1\nline2"))
for scanner.Scan() {
    fmt.Println(scanner.Text())
}
```

---

## 15. 型別 `Replacer`

`strings.Replacer` 可以 **一次執行多組替換**，而且是單次掃描、不會重複替換已替換的結果。
可被多個 goroutine 同時安全使用。建立一次、重複使用最有效率。

### 建構函式

#### `NewReplacer(oldnew ...string) *Replacer`
參數為成對的 `old, new, old, new, ...`。參數數量為奇數時會 panic。
比對時依 **參數順序** 優先，且替換結果不會互相重疊。

### 方法

| 方法 | 說明 |
|------|------|
| `(r *Replacer) Replace(s string) string` | 回傳替換後的字串 |
| `(r *Replacer) WriteString(w io.Writer, s string) (n int, err error)` | 把替換結果直接寫到 `w` |

```go
r := strings.NewReplacer("<", "&lt;", ">", "&gt;")
fmt.Println(r.Replace("This is <b>HTML</b>!"))
// This is &lt;b&gt;HTML&lt;/b&gt;!

r.WriteString(os.Stdout, "<p>") // &lt;p&gt;

// 互換也沒問題（不會換完又被換回來）
swap := strings.NewReplacer("a", "b", "b", "a")
fmt.Println(swap.Replace("aabb")) // "bbaa"

// 順序很重要：前面的規則優先
fmt.Println(strings.NewReplacer("a", "1", "aa", "2").Replace("aaa")) // "111"
```

---

## 速查表

| 分類 | 函式 / 方法 |
|------|------|
| 比較 | `Compare`、`EqualFold` |
| 包含 | `Contains`、`ContainsAny`、`ContainsRune`、`ContainsFunc` |
| 前後綴 | `HasPrefix`、`HasSuffix`、`CutPrefix`、`CutSuffix`、`TrimPrefix`、`TrimSuffix` |
| 搜尋 | `Index`、`IndexByte`、`IndexRune`、`IndexAny`、`IndexFunc`、`LastIndex`、`LastIndexByte`、`LastIndexAny`、`LastIndexFunc` |
| 計數 | `Count` |
| 切割 | `Split`、`SplitN`、`SplitAfter`、`SplitAfterN`、`Fields`、`FieldsFunc`、`Cut` |
| 迭代器 | `SplitSeq`、`SplitAfterSeq`、`FieldsSeq`、`FieldsFuncSeq`、`Lines` |
| 合併 | `Join`、`Repeat` |
| 取代 | `Replace`、`ReplaceAll`、`Map`、`ToValidUTF8` |
| 大小寫 | `ToUpper`、`ToLower`、`ToTitle`、`ToUpperSpecial`、`ToLowerSpecial`、`ToTitleSpecial`、`Title`（棄用） |
| 修剪 | `TrimSpace`、`Trim`、`TrimLeft`、`TrimRight`、`TrimFunc`、`TrimLeftFunc`、`TrimRightFunc` |
| 其他 | `Clone` |
| `Builder` | `WriteString`、`WriteByte`、`WriteRune`、`Write`、`String`、`Len`、`Cap`、`Grow`、`Reset` |
| `Reader` | `NewReader`、`Read`、`ReadAt`、`ReadByte`、`UnreadByte`、`ReadRune`、`UnreadRune`、`Seek`、`WriteTo`、`Len`、`Size`、`Reset` |
| `Replacer` | `NewReplacer`、`Replace`、`WriteString` |

> 相關套件：`strconv`（字串 ↔ 數字轉換）、`unicode`（字元分類）、`unicode/utf8`（UTF-8 編解碼）、`bytes`（API 幾乎與 `strings` 相同，但作用於 `[]byte`）。
