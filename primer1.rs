fn main() {
    let mut x: i32 = 10;
    let mes: i32 = 3;
    let day = match mes {
        2 => 28,
        4 | 6 | 9 | 11 => 30,
        13..=19 => 50,
        _ => 31
    };
}
