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
        "Untuk game Kirikiri klasik (Kirikiri 2) yang tidak jalan di Kirikiroid2 karena arsipnya terenkripsi.\n\n• Pilih Folder game (berisi .xp3; sub-folder ikut diproses) dan Folder hasil.\n• Setiap .xp3 dibongkar dengan kunci yang terdeteksi otomatis dari checksum arsip (tanpa enkripsi, XOR 1 byte, atau kunci per file dari Adler-32), lalu ditulis ulang sebagai XP3 polos dengan nama yang sama. Hasilnya dibaca balik dan checksum tiap file dibandingkan.\n• Skrip dipatch otomatis: pemeriksaan tanda tangan (sigcheck.dll di release.ks) dan pemeriksaan file <nama exe>.cf dilewati, karena keduanya selalu gagal di Kirikiroid2.\n• Plugin Windows (.dll/.tpm) yang masih dipanggil skrip dicantumkan di laporan. File .sig dan xp3dec.tpm tidak diperlukan lagi.\n• Salin hasilnya ke folder game (ganti yang lama), lalu buka di Kirikiroid2. File asli tidak diubah, jadi simpan cadangannya.\n• Arsip kosong disalin apa adanya.",
        "For classic KiriKiri (KiriKiri 2) games that do not run in Kirikiroid2 because the archives are encrypted.\n\n• Pick the Game folder (with .xp3 files; sub-folders are included) and an Output folder.\n• Every .xp3 is decrypted with the key detected from the archive's checksums (no encryption, a 1-byte XOR, or the per-file key from the Adler-32) and rewritten as a plain XP3 with the same name. The result is read back and every file's checksum is compared.\n• Scripts are patched automatically: the signature check (sigcheck.dll in release.ks) and the <exe name>.cf file check are skipped, because both always fail in Kirikiroid2.\n• Windows plugins (.dll/.tpm) that scripts still request are listed in the report. The .sig files and xp3dec.tpm are no longer needed.\n• Copy the result over the game files, then open the game in Kirikiroid2. Your originals are not changed, so keep them as a backup.\n• Empty archives are copied as they are.",
        "アーカイブが暗号化されていてKirikiroid2で動かない旧KiriKiri（KiriKiri 2）ゲーム向けです。\n\n• ゲームフォルダ（.xp3を含む。サブフォルダも対象）と出力フォルダを選びます。\n• 各.xp3は、アーカイブのチェックサムから自動検出した鍵（暗号なし、1バイトXOR、Adler-32によるファイルごとの鍵）で復号し、同名の暗号なしXP3として書き出します。結果は読み戻して各ファイルのチェックサムを照合します。\n• スクリプトは自動でパッチされます：署名チェック（release.ks内のsigcheck.dll）と<exe名>.cfファイルのチェックはKirikiroid2では常に失敗するため省略されます。\n• スクリプトが呼び出すWindowsプラグイン（.dll/.tpm）はレポートに表示されます。.sigファイルとxp3dec.tpmはもう不要です。\n• 結果をゲームフォルダに上書きコピーし、Kirikiroid2で開きます。元のファイルは変更されないのでバックアップとして保管してください。\n• 空のアーカイブはそのままコピーされます。",
        "适用于因归档加密而无法在 Kirikiroid2 中运行的经典 KiriKiri（KiriKiri 2）游戏。\n\n• 选择游戏文件夹（含 .xp3，子文件夹也会处理）和输出文件夹。\n• 每个 .xp3 使用根据归档校验和自动检测到的密钥（无加密、1 字节 XOR，或来自 Adler-32 的逐文件密钥）解密，并以同名无加密 XP3 重写。结果会被回读，并逐文件比对校验和。\n• 脚本会被自动修补：跳过签名检查（release.ks 中的 sigcheck.dll）和 <exe 名>.cf 文件检查，因为它们在 Kirikiroid2 中总会失败。\n• 脚本仍请求的 Windows 插件（.dll/.tpm）会列在报告中。.sig 文件和 xp3dec.tpm 不再需要。\n• 把结果覆盖复制到游戏文件夹，再用 Kirikiroid2 打开。原文件不会被修改，请留作备份。\n• 空归档按原样复制。",
        "아카이브가 암호화되어 Kirikiroid2에서 실행되지 않는 구형 KiriKiri(KiriKiri 2) 게임용입니다.\n\n• 게임 폴더(.xp3 포함, 하위 폴더도 처리)와 출력 폴더를 선택합니다.\n• 각 .xp3는 아카이브 체크섬에서 자동 감지한 키(암호 없음, 1바이트 XOR, Adler-32 기반 파일별 키)로 복호화해 같은 이름의 암호 없는 XP3로 다시 씁니다. 결과를 다시 읽어 각 파일의 체크섬을 비교합니다.\n• 스크립트는 자동으로 패치됩니다: 서명 검사(release.ks의 sigcheck.dll)와 <exe 이름>.cf 파일 검사는 Kirikiroid2에서 항상 실패하므로 건너뜁니다.\n• 스크립트가 여전히 요청하는 Windows 플러그인(.dll/.tpm)은 보고서에 표시됩니다. .sig 파일과 xp3dec.tpm은 더 이상 필요 없습니다.\n• 결과를 게임 폴더에 덮어쓴 뒤 Kirikiroid2로 여세요. 원본은 변경되지 않으므로 백업으로 보관하세요.\n• 빈 아카이브는 그대로 복사됩니다.",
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
        "Untuk game Kirikiri klasik (Kirikiri 2) yang tidak jalan di Kirikiroid2 karena arsipnya terenkripsi.\n\n• Pilih Folder game (berisi .xp3; sub-folder ikut diproses) dan Folder hasil.\n• Setiap .xp3 dibongkar dengan kunci yang terdeteksi otomatis dari checksum arsip (tanpa enkripsi, XOR 1 byte, atau kunci per file dari Adler-32), lalu ditulis ulang sebagai XP3 polos dengan nama yang sama. Hasilnya dibaca balik dan checksum tiap file dibandingkan.\n• Skrip dipatch otomatis: pemeriksaan tanda tangan (sigcheck.dll di release.ks) dan pemeriksaan file <nama exe>.cf dilewati, karena keduanya selalu gagal di Kirikiroid2.\n• Plugin Windows (.dll/.tpm) yang masih dipanggil skrip dicantumkan di laporan. File .sig dan xp3dec.tpm tidak diperlukan lagi.\n• Salin hasilnya ke folder game (ganti yang lama), lalu buka di Kirikiroid2. File asli tidak diubah, jadi simpan cadangannya.\n• Arsip kosong disalin apa adanya.\n\n• Khusus KirikiriZ: arsip yang memakai Cxdec Hxv4 (nama file disimpan sebagai hash, terlihat sebagai karakter acak) dikenali dan dilaporkan per arsip, tetapi belum bisa didekripsi. Arsip KirikiriZ biasa (tanpa Hxv4) diproses sama seperti Patch Kirikiri Klasik.\n• Khusus KirikiriZ: jika ada sysscn/AfterInit.tjs, skrip itu diganti pembungkus kecil (aslinya disimpan sebagai AfterInit_k2orig.tjs) supaya galat menu resetSysArgRadioMenuParent (\"Not a function or invalid method/property type\") dicatat dan dilewati, bukan menghentikan game di Kirikiroid2. Pembungkus yang sama memberi WIN32Dialog konstanta (MB_YESNO, IDYES, ...) dan messageBox yang menjawab Ya / OK, karena plugin Windows-nya tidak ada. registerHotKey / unregisterHotKey (hotkey print screen) dibuat selalu berhasil.",
        "For classic KiriKiri (KiriKiri 2) games that do not run in Kirikiroid2 because the archives are encrypted.\n\n• Pick the Game folder (with .xp3 files; sub-folders are included) and an Output folder.\n• Every .xp3 is decrypted with the key detected from the archive's checksums (no encryption, a 1-byte XOR, or the per-file key from the Adler-32) and rewritten as a plain XP3 with the same name. The result is read back and every file's checksum is compared.\n• Scripts are patched automatically: the signature check (sigcheck.dll in release.ks) and the <exe name>.cf file check are skipped, because both always fail in Kirikiroid2.\n• Windows plugins (.dll/.tpm) that scripts still request are listed in the report. The .sig files and xp3dec.tpm are no longer needed.\n• Copy the result over the game files, then open the game in Kirikiroid2. Your originals are not changed, so keep them as a backup.\n• Empty archives are copied as they are.\n\n• KiriKiri Z specifics: archives that use Cxdec Hxv4 (file names stored as hashes, shown as random characters) are recognised and reported per archive, but cannot be decrypted yet. Ordinary KiriKiri Z archives (without Hxv4) are processed exactly like the Classic KiriKiri Patch.\n• KiriKiri Z specifics: if sysscn/AfterInit.tjs exists, it is replaced by a small wrapper (the original is kept as AfterInit_k2orig.tjs) so the menu error in resetSysArgRadioMenuParent (\"Not a function or invalid method/property type\") is logged and skipped instead of stopping the game in Kirikiroid2. The same wrapper gives WIN32Dialog its constants (MB_YESNO, IDYES, ...) and a messageBox that answers Yes / OK, because the Windows plugin is missing. registerHotKey / unregisterHotKey (the print-screen hotkey) are made to always succeed.",
        "アーカイブが暗号化されていてKirikiroid2で動かない旧KiriKiri（KiriKiri 2）ゲーム向けです。\n\n• ゲームフォルダ（.xp3を含む。サブフォルダも対象）と出力フォルダを選びます。\n• 各.xp3は、アーカイブのチェックサムから自動検出した鍵（暗号なし、1バイトXOR、Adler-32によるファイルごとの鍵）で復号し、同名の暗号なしXP3として書き出します。結果は読み戻して各ファイルのチェックサムを照合します。\n• スクリプトは自動でパッチされます：署名チェック（release.ks内のsigcheck.dll）と<exe名>.cfファイルのチェックはKirikiroid2では常に失敗するため省略されます。\n• スクリプトが呼び出すWindowsプラグイン（.dll/.tpm）はレポートに表示されます。.sigファイルとxp3dec.tpmはもう不要です。\n• 結果をゲームフォルダに上書きコピーし、Kirikiroid2で開きます。元のファイルは変更されないのでバックアップとして保管してください。\n• 空のアーカイブはそのままコピーされます。\n\n• KiriKiriZ固有：Cxdec Hxv4を使うアーカイブ（ファイル名がハッシュで保存され、ランダムな文字に見えます）は検出してアーカイブごとに報告しますが、まだ復号できません。Hxv4でない通常のKiriKiriZアーカイブは旧KiriKiriパッチと同じ方法で処理されます。",
        "适用于因归档加密而无法在 Kirikiroid2 中运行的经典 KiriKiri（KiriKiri 2）游戏。\n\n• 选择游戏文件夹（含 .xp3，子文件夹也会处理）和输出文件夹。\n• 每个 .xp3 使用根据归档校验和自动检测到的密钥（无加密、1 字节 XOR，或来自 Adler-32 的逐文件密钥）解密，并以同名无加密 XP3 重写。结果会被回读，并逐文件比对校验和。\n• 脚本会被自动修补：跳过签名检查（release.ks 中的 sigcheck.dll）和 <exe 名>.cf 文件检查，因为它们在 Kirikiroid2 中总会失败。\n• 脚本仍请求的 Windows 插件（.dll/.tpm）会列在报告中。.sig 文件和 xp3dec.tpm 不再需要。\n• 把结果覆盖复制到游戏文件夹，再用 Kirikiroid2 打开。原文件不会被修改，请留作备份。\n• 空归档按原样复制。\n\n• KiriKiriZ 特别说明：使用 Cxdec Hxv4 的归档（文件名以哈希保存，显示为乱码字符）会被识别并逐个归档报告，但暂时无法解密。普通的（不含 Hxv4）KiriKiriZ 归档与经典 KiriKiri 补丁的处理方式完全相同。",
        "아카이브가 암호화되어 Kirikiroid2에서 실행되지 않는 구형 KiriKiri(KiriKiri 2) 게임용입니다.\n\n• 게임 폴더(.xp3 포함, 하위 폴더도 처리)와 출력 폴더를 선택합니다.\n• 각 .xp3는 아카이브 체크섬에서 자동 감지한 키(암호 없음, 1바이트 XOR, Adler-32 기반 파일별 키)로 복호화해 같은 이름의 암호 없는 XP3로 다시 씁니다. 결과를 다시 읽어 각 파일의 체크섬을 비교합니다.\n• 스크립트는 자동으로 패치됩니다: 서명 검사(release.ks의 sigcheck.dll)와 <exe 이름>.cf 파일 검사는 Kirikiroid2에서 항상 실패하므로 건너뜁니다.\n• 스크립트가 여전히 요청하는 Windows 플러그인(.dll/.tpm)은 보고서에 표시됩니다. .sig 파일과 xp3dec.tpm은 더 이상 필요 없습니다.\n• 결과를 게임 폴더에 덮어쓴 뒤 Kirikiroid2로 여세요. 원본은 변경되지 않으므로 백업으로 보관하세요.\n• 빈 아카이브는 그대로 복사됩니다.\n\n• KiriKiriZ 전용: Cxdec Hxv4를 사용하는 아카이브(파일 이름이 해시로 저장되어 임의 문자처럼 보임)는 감지해 아카이브별로 보고하지만 아직 복호화할 수 없습니다. Hxv4가 아닌 일반 KiriKiriZ 아카이브는 구형 KiriKiri 패치와 똑같이 처리됩니다.",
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
