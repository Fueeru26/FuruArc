package com.furuarc.i18n

import com.furuarc.settings.Lang

/** Text of the Kirikiroid2 patch menu (classic KiriKiri games). */
class KrkrPatchStr(private val lang: Lang) {
    private fun p(idT: String, en: String, ja: String, zh: String, ko: String) = when (lang) { Lang.ID -> idT; Lang.JA -> ja; Lang.ZH -> zh; Lang.KO -> ko; else -> en }

    val menuTitle get() = p("Patch Kirikiroid2", "Kirikiroid2 Patch", "Kirikiroid2パッチ", "Kirikiroid2 补丁", "Kirikiroid2 패치")
    val menuSub get() = p(
        "Siapkan game Kirikiri agar bisa dimainkan di Kirikiroid2 (klasik atau KirikiriZ)",
        "Prepare a KiriKiri game so it can be played in Kirikiroid2 (classic or KiriKiri Z)",
        "KiriKiriゲームをKirikiroid2で遊べるように準備します（旧版またはKiriKiriZ）",
        "让 KiriKiri 游戏可在 Kirikiroid2 中运行（经典版或 KiriKiriZ）",
        "KiriKiri 게임을 Kirikiroid2에서 실행할 수 있게 준비합니다(구형 또는 KiriKiriZ)",
    )
    val classicTitle get() = p("Patch Kirikiri Klasik", "Classic KiriKiri Patch", "旧KiriKiriパッチ", "经典 KiriKiri 补丁", "구형 KiriKiri 패치")
    val classicSub get() = p(
        "Ubah arsip XP3 game Kirikiri klasik menjadi arsip polos agar bisa dimainkan di Kirikiroid2",
        "Turn the XP3 archives of a classic KiriKiri game into plain archives so it can be played in Kirikiroid2",
        "旧KiriKiriゲームのXP3を暗号なしのXP3に変換し、Kirikiroid2で遊べるようにします",
        "把经典 KiriKiri 游戏的 XP3 转为无加密的 XP3，以便在 Kirikiroid2 中运行",
        "구형 KiriKiri 게임의 XP3를 암호 없는 XP3로 변환해 Kirikiroid2에서 실행할 수 있게 합니다",
    )
    val zTitle get() = p("Patch KirikiriZ", "KiriKiri Z Patch", "KiriKiriZパッチ", "KiriKiriZ 补丁", "KiriKiriZ 패치")
    val zSub get() = p(
        "Dekripsi arsip KirikiriZ (termasuk Hxv4) dan siapkan skrip agar bisa dimainkan di Kirikiroid2",
        "Decrypt the archives of a KiriKiri Z game (Hxv4 included) and prepare its scripts for Kirikiroid2",
        "KiriKiriZのアーカイブ（Hxv4含む）を復号し、Kirikiroid2向けにスクリプトを整えます",
        "解密 KiriKiriZ 归档（含 Hxv4）并整理脚本以便在 Kirikiroid2 中运行",
        "KiriKiriZ 아카이브(Hxv4 포함)를 복호화하고 Kirikiroid2용으로 스크립트를 정리합니다",
    )
    val title get() = classicTitle
    val pickIn get() = p("Folder game (berisi file .xp3)", "Game folder (with the .xp3 files)", "ゲームフォルダ（.xp3を含む）", "游戏文件夹（含 .xp3）", "게임 폴더(.xp3 포함)")
    val pickOut get() = p("Folder hasil patch", "Patch output folder", "パッチの出力フォルダ", "补丁输出文件夹", "패치 출력 폴더")
    val hint get() = p(
        "Semua .xp3 di folder game dibongkar lalu ditulis ulang sebagai XP3 polos dengan nama yang sama. Salin hasilnya ke folder game (ganti yang lama), lalu buka di Kirikiroid2. File asli tidak diubah.",
        "Every .xp3 in the game folder is decrypted and rewritten as a plain XP3 with the same name. Copy the result over the game files, then open the game in Kirikiroid2. Your originals are not changed.",
        "ゲームフォルダ内のすべての.xp3を復号し、同名の暗号なしXP3として書き出します。結果をゲームフォルダに上書きコピーし、Kirikiroid2で開きます。元のファイルは変更されません。",
        "解密游戏文件夹中所有 .xp3，并以同名无加密 XP3 重写。把结果覆盖复制到游戏文件夹，再用 Kirikiroid2 打开。原文件不会被修改。",
        "게임 폴더의 모든 .xp3를 복호화해 같은 이름의 암호 없는 XP3로 다시 씁니다. 결과를 게임 폴더에 덮어쓴 뒤 Kirikiroid2로 여세요. 원본은 변경되지 않습니다.",
    )
    val start get() = p("Buat patch", "Create patch", "パッチを作成", "生成补丁", "패치 만들기")
    val cancel get() = p("Batalkan", "Cancel", "キャンセル", "取消", "취소")
    fun progress(label: String, done: Int, total: Int) = "$label  ($done/$total)"
    val resultTitle get() = p("Hasil patch", "Patch result", "パッチの結果", "补丁结果", "패치 결과")
    fun summary(ok: Int, total: Int) = p("$ok dari $total arsip berhasil dikonversi", "$ok of $total archives converted", "$total 個中 $ok 個を変換しました", "$total 个归档中 $ok 个转换成功", "$total 개 중 $ok 개 변환 완료")
    val none get() = p("Tidak ada file .xp3 di folder ini.", "No .xp3 files in this folder.", "このフォルダに.xp3がありません。", "此文件夹中没有 .xp3。", "이 폴더에 .xp3가 없습니다.")
    fun modeText(mode: String): String = when {
        mode == "plain" -> p("tidak terenkripsi", "not encrypted", "暗号なし", "未加密", "암호 없음")
        mode == "per-file" -> p("kunci per file (Adler-32)", "per-file key (Adler-32)", "ファイル別の鍵（Adler-32）", "按文件密钥（Adler-32）", "파일별 키(Adler-32)")
        mode == "hxv4" -> "Cxdec Hxv4"
        mode == "empty" -> p("arsip kosong (disalin)", "empty archive (copied)", "空のアーカイブ（コピー）", "空归档（已复制）", "빈 아카이브(복사)")
        mode.startsWith("xor:") -> p("XOR satu byte 0x", "single-byte XOR 0x", "1バイトXOR 0x", "单字节 XOR 0x", "1바이트 XOR 0x") + mode.removePrefix("xor:")
        else -> p("enkripsi tidak dikenali", "encryption not recognised", "暗号方式が不明", "无法识别加密方式", "알 수 없는 암호화")
    }
    val hxv4Error get() = p(
        "Arsip memakai enkripsi Cxdec Hxv4 (nama file berupa hash). Belum bisa diproses di sini.",
        "This archive uses Cxdec Hxv4 encryption (file names are hashes). It cannot be processed here yet.",
        "このアーカイブはCxdec Hxv4暗号です（ファイル名がハッシュ）。ここではまだ処理できません。",
        "此归档使用 Cxdec Hxv4 加密（文件名为哈希）。暂时无法在此处理。",
        "이 아카이브는 Cxdec Hxv4 암호를 사용합니다(파일 이름이 해시). 아직 여기서 처리할 수 없습니다.",
    )
    val zHint get() = p(
        "Semua .xp3 di folder game dibongkar lalu ditulis ulang sebagai XP3 polos dengan nama yang sama. Arsip Cxdec Hxv4 dikenali dan dilaporkan. Salin hasilnya ke folder game (ganti yang lama), lalu buka di Kirikiroid2. File asli tidak diubah.",
        "Every .xp3 in the game folder is decrypted and rewritten as a plain XP3 with the same name. Cxdec Hxv4 archives are recognised and reported. Copy the result over the game files, then open the game in Kirikiroid2. Your originals are not changed.",
        "ゲームフォルダ内のすべての.xp3を復号し、同名の暗号なしXP3として書き出します。Cxdec Hxv4のアーカイブは検出して報告します。結果をゲームフォルダに上書きコピーし、Kirikiroid2で開きます。元のファイルは変更されません。",
        "解密游戏文件夹中所有 .xp3，并以同名无加密 XP3 重写。会识别并报告 Cxdec Hxv4 归档。把结果覆盖复制到游戏文件夹，再用 Kirikiroid2 打开。原文件不会被修改。",
        "게임 폴더의 모든 .xp3를 복호화해 같은 이름의 암호 없는 XP3로 다시 씁니다. Cxdec Hxv4 아카이브는 감지해 보고합니다. 결과를 게임 폴더에 덮어쓴 뒤 Kirikiroid2로 여세요. 원본은 변경되지 않습니다.",
    )
    fun files(n: Int) = p("$n file", "$n files", "$n ファイル", "$n 个文件", "$n 파일")
    fun patchedText(names: String) = p("Diubah: $names", "Changed: $names", "変更: $names", "已修改：$names", "변경: $names")
    fun mismatch(n: Int) = p("$n file tidak cocok dengan checksum", "$n files do not match their checksum", "$n 個のファイルがチェックサム不一致", "$n 个文件校验和不匹配", "$n 개 파일 체크섬 불일치")
    val verified get() = p("Terverifikasi: setiap file dibaca ulang dan cocok dengan checksum asli", "Verified: every file was read back and matches the original checksum", "検証済み: すべてのファイルを読み直し、元のチェックサムと一致", "已验证：每个文件重读后与原校验和一致", "검증됨: 모든 파일을 다시 읽어 원래 체크섬과 일치")
    val pluginsTitle get() = p("Plugin yang masih dipanggil skrip", "Plugins still requested by scripts", "スクリプトが要求するプラグイン", "脚本仍请求的插件", "스크립트가 요청하는 플러그인")
    val pluginsNote get() = p(
        "Kirikiroid2 tidak bisa memuat DLL Windows. Plugin yang tidak punya padanan bawaan di Kirikiroid2 bisa menyebabkan error saat game berjalan. Ini belum dapat dipastikan dari sini, jadi uji di perangkat.",
        "Kirikiroid2 cannot load Windows DLLs. A plugin without a built-in equivalent in Kirikiroid2 can cause an error while the game runs. This cannot be confirmed from here, so test it on the device.",
        "Kirikiroid2はWindowsのDLLを読み込めません。Kirikiroid2に同等の内蔵機能がないプラグインは実行時にエラーになることがあります。ここでは確認できないため、端末で確認してください。",
        "Kirikiroid2 无法加载 Windows DLL。没有内置等效实现的插件可能导致运行时出错。此处无法确认，请在设备上测试。",
        "Kirikiroid2는 Windows DLL을 불러올 수 없습니다. 내장 대체 기능이 없는 플러그인은 실행 중 오류를 일으킬 수 있습니다. 여기서는 확인할 수 없으니 기기에서 테스트하세요.",
    )
    val nextSteps get() = p(
        "Langkah berikut: salin file hasil ke folder game (ganti file .xp3 yang lama), lalu buka folder game itu di Kirikiroid2. Hasilnya belum pernah diuji di Kirikiroid2 oleh pembuat aplikasi.",
        "Next: copy the result over the .xp3 files in the game folder, then open that folder in Kirikiroid2. The result has not been tested in Kirikiroid2 by the app's author.",
        "次の手順: 結果をゲームフォルダの.xp3に上書きコピーし、そのフォルダをKirikiroid2で開きます。結果はアプリ作者によるKirikiroid2での動作確認は行われていません。",
        "下一步：把结果覆盖复制到游戏文件夹的 .xp3 上，然后在 Kirikiroid2 中打开该文件夹。应用作者尚未在 Kirikiroid2 中测试过结果。",
        "다음 단계: 결과를 게임 폴더의 .xp3에 덮어쓴 뒤 Kirikiroid2에서 그 폴더를 여세요. 결과는 앱 제작자가 Kirikiroid2에서 테스트하지 않았습니다.",
    )
}

fun krkrPatchStr(lang: Lang) = KrkrPatchStr(lang)
