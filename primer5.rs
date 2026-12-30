fn main() {
    let a = 7;
    let b = match a * 2 - 1 {
        1 | 3 | 5 => 0,
        6..=20 => match a {
            7 => 100,
            _ => 200
        },
        _ => -1
    };
}
