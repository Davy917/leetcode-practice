# Go `strconv` 套件介紹

> 以 Go 1.26 為準。`strconv`（string conversion）是 Go 標準庫中負責
> **基本型別（int、uint、float、bool、complex）與字串互相轉換**，以及 **Go 字面值引號處理** 的套件。
> 它是套件（package），主要由函式組成；唯一有方法的型別是 `NumError`。

```go
import "strconv"
```

---

## 目錄

1. [基本觀念：命名規則](#基本觀念命名規則)
2. [常數與變數](#1-常數與變數)
3. [整數 ↔ 字串](#2-整數--字串)
4. [浮點數 ↔ 字串](#3-浮點數--字串)
5. [布林 ↔ 字串](#4-布林--字串)
6. [複數 ↔ 字串](#5-複數--字串)
7. [Append 系列（寫進 []byte）](#6-append-系列寫進-byte)
8. [Quote 系列（加引號 / 跳脫）](#7-quote-系列加引號--跳脫)
9. [Unquote 系列（去引號 / 反跳脫）](#8-unquote-系列去引號--反跳脫)
10. [字元判斷](#9-字元判斷)
11. [錯誤型別 `NumError`](#10-錯誤型別-numerror)
12. [速查表](#速查表)

---

## 基本觀念：命名規則

`strconv` 的函式名稱很有規律，記住前綴就能猜出用途：

| 前綴 | 方向 | 範例 |
|------|------|------|
| `Parse...` | 字串 → 值（會回傳 `error`） | `ParseInt`、`ParseFloat`、`ParseBool` |
| `Format...` | 值 → 字串 | `FormatInt`、`FormatFloat`、`FormatBool` |
| `Append...` | 值 → 字串，**附加到 `[]byte` 後面** | `AppendInt`、`AppendQuote` |
| `Quote...` | 字串 → 帶引號的 Go 字面值 | `Quote`、`QuoteRune` |
| `Unquote...` | Go 字面值 → 原始字串 | `Unquote`、`UnquoteChar` |

另外兩個最常用的捷徑：

- `Atoi`（ASCII to integer）＝ `ParseInt(s, 10, 0)` 再轉成 `int`
- `Itoa`（integer to ASCII）＝ `FormatInt(int64(i), 10)`

> ⚠️ 新手常見錯誤：`string(65)` 得到的是 `"A"`（把數字當 Unicode 碼點），不是 `"65"`！
> 數字轉字串請用 `strconv.Itoa(65)`。

---

## 1. 常數與變數

### `const IntSize`
目前平台 `int` / `uint` 的位元數：64 位元系統為 `64`，32 位元系統為 `32`。

```go
fmt.Println(strconv.IntSize) // 64
```

### `var ErrRange`
數值 **超出目標型別範圍** 時使用的錯誤：`errors.New("value out of range")`。

### `var ErrSyntax`
字串 **格式不合法** 時使用的錯誤：`errors.New("invalid syntax")`。

這兩個錯誤會被包在 `*NumError` 裡回傳，可用 `errors.Is` 判斷（見 [NumError](#10-錯誤型別-numerror)）。

---

## 2. 整數 ↔ 字串

### `Atoi(s string) (int, error)`
把十進位字串轉成 `int`。最常用的「字串轉數字」。

```go
n, err := strconv.Atoi("123")  // 123, nil
n, err = strconv.Atoi("12a")   // 0, strconv.Atoi: parsing "12a": invalid syntax
n, err = strconv.Atoi(" 12")   // 0, invalid syntax（不會自動去空白！）
```

> 讀輸入時常要先 `strings.TrimSpace` 再 `Atoi`。

### `Itoa(i int) string`
把 `int` 轉成十進位字串。

```go
strconv.Itoa(123)  // "123"
strconv.Itoa(-45)  // "-45"
```

### `ParseInt(s string, base int, bitSize int) (i int64, err error)`
把字串轉成有號整數，功能比 `Atoi` 完整。

- `base`：進位制，`2` ~ `36`。
  若為 **`0`**，則依字串前綴自動判斷：`0x`/`0X` → 16、`0b`/`0B` → 2、`0o`/`0O` 或 `0` → 8、其他 → 10，
  而且 **只有 base 為 0 時允許底線** `_`（如 `1_000`）。
- `bitSize`：結果要能放進幾位元的整數：`0`（=int）、`8`、`16`、`32`、`64`。
  回傳值型別永遠是 `int64`，需要自己再轉型。
- 超出範圍時，回傳該 bitSize 的 **最大/最小值** 並附上 `ErrRange`。

```go
strconv.ParseInt("-42", 10, 64)   // -42, nil
strconv.ParseInt("ff", 16, 64)    // 255, nil
strconv.ParseInt("1010", 2, 64)   // 10, nil
strconv.ParseInt("-0x1F", 0, 64)  // -31, nil（base 0 自動判斷）
strconv.ParseInt("1_000", 0, 64)  // 1000, nil
strconv.ParseInt("128", 10, 8)    // 127, strconv.ParseInt: parsing "128": value out of range

v, _ := strconv.ParseInt("100", 10, 32)
x := int32(v) // 自己轉回 int32
```

### `ParseUint(s string, base int, bitSize int) (uint64, error)`
同 `ParseInt`，但轉成 **無號整數**，**不接受正負號**。

```go
strconv.ParseUint("255", 10, 8) // 255, nil
strconv.ParseUint("256", 10, 8) // 255, value out of range
strconv.ParseUint("-1", 10, 64) // 0, invalid syntax
```

### `FormatInt(i int64, base int) string`
把 `int64` 依指定進位制（2 ~ 36）轉成字串，10 以上的位數用小寫 `a`~`z`。

```go
strconv.FormatInt(255, 2)   // "11111111"
strconv.FormatInt(255, 16)  // "ff"
strconv.FormatInt(-255, 16) // "-ff"
strconv.FormatInt(35, 36)   // "z"
```

### `FormatUint(i uint64, base int) string`
同上，用於 `uint64`。

```go
strconv.FormatUint(255, 8) // "377"
```

> LeetCode 實務：「轉二進位字串」直接用 `strconv.FormatInt(int64(n), 2)`；
> 「二進位字串轉數字」用 `strconv.ParseInt(s, 2, 64)`。

---

## 3. 浮點數 ↔ 字串

### `ParseFloat(s string, bitSize int) (float64, error)`
把字串轉成浮點數。

- `bitSize`：`32` 或 `64`。為 32 時，結果仍是 `float64` 型別，但數值已捨入到 float32 精度，可安全地轉成 `float32`。
- 支援十進位、科學記號（`1e10`）、十六進位浮點（`0x1p-2`）、`"Inf"`、`"+Inf"`、`"-Inf"`、`"NaN"`（不分大小寫）。
- 超出範圍時回傳 `±Inf` 並附上 `ErrRange`。

```go
strconv.ParseFloat("3.14", 64)  // 3.14, nil
strconv.ParseFloat("1e3", 64)   // 1000, nil
strconv.ParseFloat("inf", 64)   // +Inf, nil
strconv.ParseFloat("1e400", 64) // +Inf, value out of range
strconv.ParseFloat("abc", 64)   // 0, invalid syntax
```

### `FormatFloat(f float64, fmt byte, prec, bitSize int) string`
把浮點數轉成字串。參數說明：

- `fmt`：輸出格式

  | fmt | 意義 | `FormatFloat(3.1415926, fmt, 2, 64)` |
  |-----|------|------|
  | `'f'` | 一般小數 `-ddd.dddd` | `"3.14"` |
  | `'e'` | 科學記號 `-d.dddde±dd` | `"3.14e+00"` |
  | `'E'` | 科學記號（大寫 E） | `"3.14E+00"` |
  | `'g'` | 指數大時用 `'e'`，否則用 `'f'` | `"3.1"`（prec 是有效位數） |
  | `'G'` | 同 `'g'`，大寫 | `"3.1"` |
  | `'b'` | 二進位指數 `-ddddp±ddd` | — |
  | `'x'` / `'X'` | 十六進位 `-0xd.ddddp±dd` | — |

- `prec`：精度。對 `'e' 'E' 'f' 'x' 'X'` 是 **小數點後位數**；對 `'g' 'G'` 是 **有效位數**。
  **`-1` 表示「用最少位數，但能精確還原原值」**，最常用。
- `bitSize`：原始值是 `32`（float32）還是 `64`（float64），影響 `-1` 時的捨入。

```go
strconv.FormatFloat(3.1415926, 'f', 2, 64)  // "3.14"
strconv.FormatFloat(3.1415926, 'f', -1, 64) // "3.1415926"
strconv.FormatFloat(3.1415926, 'e', 2, 64)  // "3.14e+00"
strconv.FormatFloat(1.5, 'x', -1, 64)       // "0x1.8p+00"

// bitSize 的影響
f32 := float32(0.1)
strconv.FormatFloat(float64(f32), 'f', -1, 32) // "0.1"
strconv.FormatFloat(float64(f32), 'f', -1, 64) // "0.10000000149011612"
```

---

## 4. 布林 ↔ 字串

### `ParseBool(str string) (bool, error)`
接受以下值，其他一律回傳 `ErrSyntax`：

- true：`"1"`、`"t"`、`"T"`、`"TRUE"`、`"true"`、`"True"`
- false：`"0"`、`"f"`、`"F"`、`"FALSE"`、`"false"`、`"False"`

```go
strconv.ParseBool("true") // true, nil
strconv.ParseBool("0")    // false, nil
strconv.ParseBool("yes")  // false, invalid syntax
```

### `FormatBool(b bool) string`
回傳 `"true"` 或 `"false"`。

```go
strconv.FormatBool(true) // "true"
```

---

## 5. 複數 ↔ 字串

### `ParseComplex(s string, bitSize int) (complex128, error)`
把 `"a+bi"` 形式的字串轉成複數。`bitSize` 為 `64`（complex64）或 `128`（complex128）。
可選擇性地用括號包住，例如 `"(1+2i)"`。

```go
strconv.ParseComplex("1+2i", 128)   // (1+2i), nil
strconv.ParseComplex("(3-4i)", 128) // (3-4i), nil
```

### `FormatComplex(c complex128, fmt byte, prec, bitSize int) string`
把複數轉成 `"(a+bi)"` 形式。`fmt`、`prec` 規則同 `FormatFloat`；`bitSize` 為 `64` 或 `128`。

```go
strconv.FormatComplex(complex(1, 2), 'f', 1, 128) // "(1.0+2.0i)"
```

---

## 6. Append 系列（寫進 []byte）

和對應的 `Format...` / `Quote...` 功能相同，差別在於：**把結果附加到 `dst` 後面並回傳擴充後的 slice**。
好處是可以重複使用同一塊緩衝區，**避免產生中間字串、減少記憶體配置**，適合效能敏感的場合（例如大量輸出）。

| 函式 | 對應函式 |
|------|------|
| `AppendInt(dst []byte, i int64, base int) []byte` | `FormatInt` |
| `AppendUint(dst []byte, i uint64, base int) []byte` | `FormatUint` |
| `AppendFloat(dst []byte, f float64, fmt byte, prec, bitSize int) []byte` | `FormatFloat` |
| `AppendBool(dst []byte, b bool) []byte` | `FormatBool` |
| `AppendQuote(dst []byte, s string) []byte` | `Quote` |
| `AppendQuoteToASCII(dst []byte, s string) []byte` | `QuoteToASCII` |
| `AppendQuoteToGraphic(dst []byte, s string) []byte` | `QuoteToGraphic` |
| `AppendQuoteRune(dst []byte, r rune) []byte` | `QuoteRune` |
| `AppendQuoteRuneToASCII(dst []byte, r rune) []byte` | `QuoteRuneToASCII` |
| `AppendQuoteRuneToGraphic(dst []byte, r rune) []byte` | `QuoteRuneToGraphic` |

> 注意：沒有 `AppendComplex`。

```go
buf := []byte("int: ")
buf = strconv.AppendInt(buf, -42, 10)
buf = append(buf, ", float: "...)
buf = strconv.AppendFloat(buf, 3.14, 'f', 2, 64)
buf = append(buf, ", bool: "...)
buf = strconv.AppendBool(buf, true)
buf = append(buf, ", quote: "...)
buf = strconv.AppendQuote(buf, "Go")
buf = append(buf, ", rune: "...)
buf = strconv.AppendQuoteRune(buf, '☺')
fmt.Println(string(buf))
// int: -42, float: 3.14, bool: true, quote: "Go", rune: '☺'

// 重複使用緩衝區：輸出大量數字
out := make([]byte, 0, 1024)
for i := 0; i < 5; i++ {
    out = strconv.AppendInt(out, int64(i*i), 10)
    out = append(out, ' ')
}
os.Stdout.Write(out) // 0 1 4 9 16
```

---

## 7. Quote 系列（加引號 / 跳脫）

把字串或字元轉成 **合法的 Go 字面值**：前後加上引號，並把控制字元、不可列印字元轉成跳脫序列（`\n`、`\t`、`世`…）。
常用於 log、除錯輸出（效果等同 `fmt.Printf("%q", s)`）。

三種變體的差別在於「哪些字元保留原樣」：

| 變體 | 保留原樣的字元 | 其餘 |
|------|------|------|
| `Quote` / `QuoteRune` | `IsPrint` 為 true 的字元（含中文等可列印 Unicode） | 跳脫 |
| `QuoteToASCII` / `QuoteRuneToASCII` | 只有 ASCII 可列印字元 | 非 ASCII 全部轉成 `\uXXXX` |
| `QuoteToGraphic` / `QuoteRuneToGraphic` | `IsGraphic` 為 true 的字元（比 Print 多了各種 Unicode 空白，如 `U+00A0`、全形空白） | 跳脫 |

### `Quote(s string) string`
用 **雙引號** 包住字串並跳脫。

```go
strconv.Quote("Hello, 世界\n") // "\"Hello, 世界\\n\""，印出來是 "Hello, 世界\n"
strconv.Quote(`a"b`)          // 印出 "a\"b"
```

### `QuoteToASCII(s string) string`
同 `Quote`，但非 ASCII 字元一律轉成 `\u` 跳脫。

```go
strconv.QuoteToASCII("Hello, 世界\n") // 印出 "Hello, 世界\n"
```

### `QuoteToGraphic(s string) string`
同 `Quote`，但 Unicode 圖形字元（含特殊空白）保留原樣。

```go
strconv.Quote("☺ ")          // 印出 "☺ "
strconv.QuoteToGraphic("☺ ") // 印出 "☺ "（不換行空白保留原樣）
```

### `QuoteRune(r rune) string`
用 **單引號** 包住一個字元。

```go
strconv.QuoteRune('☺')  // 印出 '☺'
strconv.QuoteRune('\n') // 印出 '\n'
```

### `QuoteRuneToASCII(r rune) string`

```go
strconv.QuoteRuneToASCII('☺') // 印出 '☺'
```

### `QuoteRuneToGraphic(r rune) string`

```go
strconv.QuoteRune(' ')          // 印出 ' '
strconv.QuoteRuneToGraphic(' ') // 印出 ' '（不換行空白保留原樣）
```

### `CanBackquote(s string) bool`
判斷 `s` 能不能 **原封不動** 地放進反引號（raw string）`` `...` `` 中。
條件：單行、不含反引號、除了 tab 以外沒有控制字元。

```go
strconv.CanBackquote("Fran & Freddie's Diner ☺") // true
strconv.CanBackquote("a\tb")                     // true（tab 可以）
strconv.CanBackquote("a\nb")                     // false（換行不行）
strconv.CanBackquote("`can't backquote this`")   // false
```

---

## 8. Unquote 系列（去引號 / 反跳脫）

### `Unquote(s string) (string, error)`
`Quote` 的反操作：把 Go 字面值（雙引號、單引號、反引號包住的）轉回原始內容。

- 雙引號：處理跳脫序列。
- 反引號：原樣取出內容。
- 單引號：必須剛好是 **一個字元**，否則回傳 `ErrSyntax`。

```go
strconv.Unquote(`"a\tb"`)       // "a	b"（真正的 tab）, nil
strconv.Unquote("`raw \\n`")    // `raw \n`（不處理跳脫）, nil
strconv.Unquote(`'☺'`)          // "☺", nil
strconv.Unquote(`'ab'`)         // "", invalid syntax
strconv.Unquote(`no quotes`)    // "", invalid syntax
```

### `UnquoteChar(s string, quote byte) (value rune, multibyte bool, tail string, err error)`
**只解析 `s` 開頭的一個字元（或一個跳脫序列）**，回傳：

- `value`：解出的字元
- `multibyte`：該字元是否需要多 byte 的 UTF-8 表示
- `tail`：剩下尚未解析的字串
- `quote`：目前所在的引號種類（`'"'` 或 `'\''`），用來判斷該引號本身是否必須被跳脫；傳 `0` 表示都不限制

適合自己寫 tokenizer / parser 時，一個字元一個字元地解析。

```go
v, mb, tail, err := strconv.UnquoteChar(`\nabc`, '"')
// v = '\n'(10), mb = false, tail = "abc", err = nil

v, mb, tail, err = strconv.UnquoteChar(`世x`, '"')
// v = '世', mb = true, tail = "x", err = nil
```

### `QuotedPrefix(s string) (string, error)`（Go 1.17+）
從 `s` 的開頭取出 **第一個完整的引號字面值**（包含引號本身），後面的內容忽略。
若 `s` 開頭不是合法的引號字串，回傳 `ErrSyntax`。

```go
strconv.QuotedPrefix(`"hello" world`) // `"hello"`, nil
strconv.QuotedPrefix("`raw` rest")    // "`raw`", nil
strconv.QuotedPrefix(`hello`)         // "", invalid syntax
```

---

## 9. 字元判斷

### `IsPrint(r rune) bool`
判斷字元是否「可列印」：依 Go 的定義為字母、標記、數字、標點、符號，以及 **ASCII 空格**（U+0020）。
（與 `unicode.IsPrint` 相同）

### `IsGraphic(r rune) bool`
判斷字元是否為「圖形字元」：比 `IsPrint` 範圍更大，另外包含所有 Unicode 空白類（Zs），例如 `U+00A0` 不換行空白、`U+3000` 全形空白。
（與 `unicode.IsGraphic` 相同）

```go
strconv.IsPrint('a')        // true
strconv.IsPrint('世')       // true
strconv.IsPrint('\n')       // false
strconv.IsPrint(' ')   // false
strconv.IsGraphic(' ') // true
```

> 這兩個函式就是 `Quote` 與 `QuoteToGraphic` 判斷「要不要跳脫」的依據。

---

## 10. 錯誤型別 `NumError`

`Parse...` 系列與 `Atoi` 失敗時，回傳的 error 實際型別是 `*NumError`。

```go
type NumError struct {
    Func string // 出錯的函式名稱（ParseBool、ParseInt、ParseUint、ParseFloat、ParseComplex、Atoi）
    Num  string // 輸入的字串
    Err  error  // 失敗原因（ErrRange、ErrSyntax，或 base/bitSize 不合法等）
}
```

### 方法

| 方法 | 說明 |
|------|------|
| `(e *NumError) Error() string` | 回傳錯誤訊息，格式：`strconv.<Func>: parsing "<Num>": <Err>` |
| `(e *NumError) Unwrap() error` | 回傳內部的 `Err`，讓 `errors.Is` / `errors.As` 可以往內找 |

```go
_, err := strconv.ParseInt("99999999999999999999", 10, 64)
fmt.Println(err)
// strconv.ParseInt: parsing "99999999999999999999": value out of range

// 判斷錯誤原因（靠 Unwrap 才能成立）
if errors.Is(err, strconv.ErrRange) {
    fmt.Println("數字太大了")
}

// 取出詳細欄位
var numErr *strconv.NumError
if errors.As(err, &numErr) {
    fmt.Println(numErr.Func) // ParseInt
    fmt.Println(numErr.Num)  // 99999999999999999999
    fmt.Println(numErr.Err)  // value out of range
}
```

---

## 速查表

| 我想要… | 用這個 |
|------|------|
| `"123"` → `123`（int） | `strconv.Atoi(s)` |
| `123` → `"123"` | `strconv.Itoa(n)` |
| 指定進位制 / 位元數解析整數 | `ParseInt(s, base, bitSize)` / `ParseUint` |
| 整數轉二進位、十六進位字串 | `FormatInt(i, 2)` / `FormatInt(i, 16)` / `FormatUint` |
| 字串 → 浮點數 | `ParseFloat(s, 64)` |
| 浮點數 → 字串（保留 2 位小數） | `FormatFloat(f, 'f', 2, 64)` |
| 浮點數 → 最短精確字串 | `FormatFloat(f, 'f', -1, 64)` |
| 字串 ↔ 布林 | `ParseBool` / `FormatBool` |
| 字串 ↔ 複數 | `ParseComplex` / `FormatComplex` |
| 不產生中間字串，直接寫進 `[]byte` | `AppendInt`、`AppendUint`、`AppendFloat`、`AppendBool`、`AppendQuote…` 系列 |
| 加上引號並跳脫（除錯輸出） | `Quote`、`QuoteToASCII`、`QuoteToGraphic`、`QuoteRune…` 系列 |
| 去掉引號並還原跳脫 | `Unquote`、`UnquoteChar`、`QuotedPrefix` |
| 能否用反引號表示 | `CanBackquote` |
| 字元是否可列印 / 圖形字元 | `IsPrint` / `IsGraphic` |
| 判斷轉換錯誤原因 | `errors.Is(err, strconv.ErrRange / ErrSyntax)`、`errors.As(err, &*NumError)` |
| 目前平台 int 位元數 | `strconv.IntSize` |

> 相關套件：`strings`（字串操作）、`fmt`（`Sprintf("%d")` 也能轉字串，但比 `strconv` 慢）、`math/big`（超出 int64 / float64 範圍的大數）。
