//自己寫的
const TreeNode = require('../datastructure/Tree/TreeNode');
/**
 * @param {TreeNode} root
 * @return {string}
 */

var serialize = function(root) {
    const dfs = (node) => {
        if(node === null) return "x"
        return String(node.val) + "(" + dfs(node.left) + "," + dfs(node.right) + ")"
    }
    return dfs(root)
};


/**
 * @param {string} data
 * @return {TreeNode}
 */
var deserialize = function(data) {
    let i = 0
    const dfs = () => {
        const node = new TreeNode(-1001)
        while (i < data.length) {
            switch (data.charAt(i)){
                case '(':
                    i++
                    node.left = dfs()
                case ',':
                    i++
                    node.right = dfs()
                case 'x' || ')':
                    i++
                    if(node.val === -1001) return null
                    return node
                case '-':
                    i++
                    node.val = cal() * -1
                    break
                default:
                    node.val = cal()
            }
        }
    }
    const cal = () => {
        let val = 0
        while (data.charAt(i) - '0' >= 0) {
            val = (val * 10) + (data.charAt(i) - '0')
            i++
        }
        return val
    }
    return dfs()
}