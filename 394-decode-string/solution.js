//自己寫的
/**
 * @param {string} s
 * @return {string}
 */
var decodeString = function(s) {
    let i = 0
    const dfs = () => {
        let arr = []
        let num = 0
        while (i < s.length){
            let c = s.charAt(i++)
            if (c === '[') {
                let a = dfs()
                for(let i = 0; i < num; i++)  arr.push(a)
                num = 0
            }
            else if (c === ']')
                return arr
            else if(c - '0' <= 9)
                num = num * 10 + (c - '0')
            else
                arr.push(c)
        }
        return arr
    }
    return dfs().toString().replaceAll(',', '')
};