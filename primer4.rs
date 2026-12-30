fn main() {
    let t: i32 = 25;
    let mut level = 0;
    level = match t {
        0..=15 => 1,
        16..=30 => t / 10,
        _ => 3
    };
}
