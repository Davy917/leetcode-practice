/**
 * @param {string} s
 * @return {string}
 */
var decodeString = function(s) {
    let i = 0
    // let result = []
    let temp = ""
    const dfs = () => {
        let num = 0
        while (i < s.length){
            let c = s.charAt(i)
            i++
            if (c === '[') {
                dfs()
            } else if (c === ']') {
                return temp
            } else if(c - '0' <= 9) {
                num = num * 10 + (c - '0')
            } else {
                temp += c
            }
            for(let i = 0; i < num; i++) {
                temp += 
            }
        }
        result.push(temp)
    }
    dfs()
    return result.join("")
};
if (require.main === module){
    console.log("Ans = ", decodeString("3[a2[j]]"))
}