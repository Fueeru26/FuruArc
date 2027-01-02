//! LCS walk for Diff.lines. Lines arrive as ids (equal text = equal id). Output: 0 same, 1 added, 2 removed.

pub fn lcs_ops(a: &[i32], b: &[i32]) -> Option<Vec<u8>> {
    let (n, m) = (a.len(), b.len());
    if (n as u64) * (m as u64) > 3_000_000 || n + m > 4_000_000 {
        return None;
    }
    let w = m + 1;
    let mut dp = vec![0u32; (n + 1) * w];
    for i in (0..n).rev() {
        for j in (0..m).rev() {
            dp[i * w + j] = if a[i] == b[j] { dp[(i + 1) * w + j + 1] + 1 } else { dp[(i + 1) * w + j].max(dp[i * w + j + 1]) };
        }
    }
    let mut ops = Vec::with_capacity(n + m);
    let (mut i, mut j) = (0, 0);
    while i < n && j < m {
        if a[i] == b[j] {
            ops.push(0);
            i += 1;
            j += 1;
        } else if dp[(i + 1) * w + j] >= dp[i * w + j + 1] {
            ops.push(2);
            i += 1;
        } else {
            ops.push(1);
            j += 1;
        }
    }
    ops.resize(ops.len() + n - i, 2);
    ops.resize(ops.len() + m - j, 1);
    Some(ops)
}
