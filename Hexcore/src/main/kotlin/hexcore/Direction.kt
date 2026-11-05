package hexcore

enum class Direction(val dq: Int, val dr: Int){
    D0(1, 0),
    D1(1, -1),
    D2(0, -1),
    D3(-1, 0),
    D4(-1, 1),
    D5(0, 1)
}
