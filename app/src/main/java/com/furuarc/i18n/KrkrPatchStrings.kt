package com.furuarc.i18n

import com.furuarc.settings.Lang

/** Text of the Kirikiroid2 patch menu (classic KiriKiri games). */
class KrkrPatchStr(private val lang: Lang) {
    private fun p(idT: String, en: String, ja: String, zh: String, ko: String) = when (lang) { Lang.ID -> idT; Lang.JA -> ja; Lang.ZH -> zh; Lang.KO -> ko; else -> en }

    val menuTitle get() = p("Patch Kirikiroid2", "Kirikiroid2 Patch", "Kirikiroid2パッチ", "Kirikiroid2 补丁", "Kirikiroid2 패치")
    val menuSub get() = p(
        "Ubah arsip XP3 Kirikiri Klasik dan KirikiriZ menjadi arsip Kirikiri2",
        "Turn the XP3 archives of classic KiriKiri and KiriKiri Z games into KiriKiri 2 archives",
        "旧KiriKiriとKiriKiriZのXP3アーカイブをKiriKiri2のアーカイブに変換します",
        "将经典 KiriKiri 和 KiriKiriZ 的 XP3 归档转换为 KiriKiri2 归档",
        "구형 KiriKiri와 KiriKiriZ의 XP3 아카이브를 KiriKiri2 아카이브로 변환합니다",
    )
    val classicTitle get() = p("Patch Kirikiri Klasik", "Classic KiriKiri Patch", "旧KiriKiriパッチ", "经典 KiriKiri 补丁", "구형 KiriKiri 패치")
    val classicSub get() = p(
        "Ubah arsip XP3 Kirikiri Klasik menjadi arsip Kirikiri2 agar bisa dimainkan di Kirikiroid2",
        "Turn the XP3 archives of classic KiriKiri games into KiriKiri 2 archives so they can be played in Kirikiroid2",
        "旧KiriKiriのXP3アーカイブをKiriKiri2のアーカイブに変換し、Kirikiroid2で遊べるようにします",
        "将经典 KiriKiri 的 XP3 归档转换为 KiriKiri2 归档，以便在 Kirikiroid2 中运行",
        "구형 KiriKiri의 XP3 아카이브를 KiriKiri2 아카이브로 변환해 Kirikiroid2에서 실행할 수 있게 합니다",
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
        "Untuk game Kirikiri klasik (Kirikiri 2) yang tidak jalan di Kirikiroid2 karena arsip XP3-nya terenkripsi.\n\n• Pilih Folder game (sub-folder ikut diproses) dan Folder hasil. File asli tidak diubah.\n• Tiap .xp3 didekripsi dengan kunci yang terdeteksi otomatis dari checksum arsip (tanpa enkripsi, XOR 1 byte, atau kunci per file dari Adler-32), ditulis ulang sebagai XP3 polos bernama sama, lalu dibaca balik dan checksum tiap file dibandingkan. Arsip kosong disalin apa adanya.\n• Skrip dipatch otomatis: pemeriksaan tanda tangan (sigcheck.dll di release.ks) dan pemeriksaan file <nama exe>.cf dilewati karena selalu gagal di Kirikiroid2.\n• Plugin Windows (.dll/.tpm) yang masih dipanggil skrip dicantumkan di laporan; file .sig dan xp3dec.tpm tidak diperlukan lagi.\n• Salin hasilnya ke folder game (ganti yang lama), lalu buka di Kirikiroid2. Simpan cadangan file asli.",
        "For classic KiriKiri (KiriKiri 2) games that do not run in Kirikiroid2 because their XP3 archives are encrypted.\n\n• Pick the Game folder (sub-folders are included) and an Output folder. Your original files are not changed.\n• Every .xp3 is decrypted with the key detected from the archive's checksums (no encryption, a 1-byte XOR, or the per-file key from the Adler-32) and rewritten as a plain XP3 with the same name; it is then read back and every file's checksum is compared. Empty archives are copied as they are.\n• Scripts are patched automatically: the signature check (sigcheck.dll in release.ks) and the <exe name>.cf file check are skipped because both always fail in Kirikiroid2.\n• Windows plugins (.dll/.tpm) that scripts still request are listed in the report; the .sig files and xp3dec.tpm are no longer needed.\n• Copy the result over the game files, then open the game in Kirikiroid2. Keep a backup of the originals.",
        "アーカイブ(XP3)が暗号化されていてKirikiroid2で動かない旧KiriKiri（KiriKiri 2）ゲーム向けです。\n\n• ゲームフォルダ（サブフォルダも対象）と出力フォルダを選びます。元のファイルは変更されません。\n• 各.xp3はアーカイブのチェックサムから自動検出した鍵（暗号なし、1バイトXOR、またはAdler-32からのファイル別の鍵）で復号し、同じ名前の暗号なしXP3として書き直します。その後、読み直して各ファイルのチェックサムを照合します。空のアーカイブはそのままコピーします。\n• スクリプトは自動でパッチされます：署名チェック（release.ksのsigcheck.dll）と<exe名>.cfファイルの確認は、Kirikiroid2では常に失敗するためスキップされます。\n• スクリプトがまだ要求するWindowsプラグイン（.dll/.tpm）はレポートに表示されます。.sigファイルとxp3dec.tpmは不要になります。\n• 結果をゲームフォルダにコピー（上書き）してから、Kirikiroid2で開いてください。元のファイルのバックアップを残してください。",
        "适用于因 XP3 归档加密而无法在 Kirikiroid2 中运行的经典 KiriKiri（KiriKiri 2）游戏。\n\n• 选择游戏文件夹（子文件夹也会处理）和输出文件夹。原文件不会被修改。\n• 每个 .xp3 使用根据归档校验和自动检测到的密钥（无加密、单字节 XOR，或由 Adler-32 得出的按文件密钥）解密，并以同名的无加密 XP3 重新写入；之后会回读并比对每个文件的校验和。空归档原样复制。\n• 脚本会自动打补丁：跳过签名检查（release.ks 中的 sigcheck.dll）和 <exe 名>.cf 文件检查，因为它们在 Kirikiroid2 中总会失败。\n• 脚本仍请求的 Windows 插件（.dll/.tpm）会列在报告中；.sig 文件和 xp3dec.tpm 不再需要。\n• 将结果复制到游戏文件夹（覆盖旧文件），然后在 Kirikiroid2 中打开。请保留原文件的备份。",
        "XP3 아카이브가 암호화되어 Kirikiroid2에서 실행되지 않는 구형 KiriKiri(KiriKiri 2) 게임용입니다.\n\n• 게임 폴더(하위 폴더 포함)와 출력 폴더를 선택합니다. 원본 파일은 변경되지 않습니다.\n• 각 .xp3는 아카이브 체크섬에서 자동 감지한 키(암호 없음, 1바이트 XOR, 또는 Adler-32에서 얻은 파일별 키)로 복호화해 같은 이름의 암호 없는 XP3로 다시 쓰고, 다시 읽어 각 파일의 체크섬을 비교합니다. 빈 아카이브는 그대로 복사합니다.\n• 스크립트는 자동으로 패치됩니다: 서명 검사(release.ks의 sigcheck.dll)와 <exe 이름>.cf 파일 확인은 Kirikiroid2에서 항상 실패하므로 건너뜁니다.\n• 스크립트가 아직 요청하는 Windows 플러그인(.dll/.tpm)은 보고서에 표시됩니다. .sig 파일과 xp3dec.tpm은 더 이상 필요 없습니다.\n• 결과를 게임 폴더에 복사(덮어쓰기)한 뒤 Kirikiroid2에서 여세요. 원본 파일은 백업해 두세요.",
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
        "Untuk game KirikiriZ yang tidak jalan di Kirikiroid2.\n\n• Pilih Folder game (sub-folder ikut diproses) dan Folder hasil. File asli tidak diubah.\n• Tiap .xp3 didekripsi dan ditulis ulang sebagai XP3 polos bernama sama, lalu diverifikasi dengan checksum. Arsip Cxdec Hxv4 (nama file berupa hash, terlihat sebagai karakter acak) dikenali dan dilaporkan per arsip, tetapi belum bisa didekripsi.\n• Jika ada sysscn/AfterInit.tjs, skrip itu diganti pembungkus kecil (aslinya disimpan sebagai AfterInit_k2orig.tjs) yang: mencatat dan melewati galat menu resetSysArgRadioMenuParent (\"Not a function or invalid method/property type\"); memberi WIN32Dialog konstanta (MB_YESNO, IDYES, ...) dan messageBox yang menjawab Ya / OK; membuat registerHotKey / unregisterHotKey selalu berhasil; membuat SystemAction global jika belum ada (dicatat di log); dan menyediakan Scripts.loadDataPack, saveDataPack, makeDataPackDigest yang tidak dimiliki Kirikiroid2.\n• Berkas data .pbd (format \"TJS/ns0\" dan varian terenkripsi \"TJS/4s0\" yang didekripsi dulu dengan ChaCha + BLAKE2s + LZ4) diubah menjadi salinan TJS \"<nama>.pbd.k2.tjs\", juga untuk berkas lepas di folder game; salin ke folder asalnya.\n• Plugin Windows (.dll/.tpm) yang masih dipanggil skrip dicantumkan di laporan.\n• Salin hasilnya ke folder game (ganti yang lama), lalu buka di Kirikiroid2. Simpan cadangan file asli.",
        "For KiriKiri Z games that do not run in Kirikiroid2.\n\n• Pick the Game folder (sub-folders are included) and an Output folder. Your original files are not changed.\n• Every .xp3 is decrypted and rewritten as a plain XP3 with the same name, then verified with its checksums. Archives that use Cxdec Hxv4 (file names stored as hashes, shown as random characters) are recognised and reported per archive, but cannot be decrypted yet.\n• If sysscn/AfterInit.tjs exists, it is replaced by a small wrapper (the original is kept as AfterInit_k2orig.tjs) that: logs and skips the menu error in resetSysArgRadioMenuParent (\"Not a function or invalid method/property type\"); gives WIN32Dialog its constants (MB_YESNO, IDYES, ...) and a messageBox that answers Yes / OK; makes registerHotKey / unregisterHotKey always succeed; creates the global SystemAction if it is missing (logged); and provides Scripts.loadDataPack, saveDataPack and makeDataPackDigest, which Kirikiroid2 lacks.\n• Packed data files (.pbd, the \"TJS/ns0\" format and its encrypted \"TJS/4s0\" variant, decrypted first with ChaCha + BLAKE2s + LZ4) are converted to TJS copies named \"<name>.pbd.k2.tjs\", also for loose files in the game folder; copy them back to the original folder.\n• Windows plugins (.dll/.tpm) that scripts still request are listed in the report.\n• Copy the result over the game files, then open the game in Kirikiroid2. Keep a backup of the originals.",
        "Kirikiroid2で動かないKiriKiriZゲーム向けです。\n\n• ゲームフォルダ（サブフォルダも対象）と出力フォルダを選びます。元のファイルは変更されません。\n• 各.xp3を復号し、同じ名前の暗号なしXP3として書き直し、チェックサムで検証します。Cxdec Hxv4（ファイル名がハッシュで、ランダムな文字に見える）を使うアーカイブは認識してアーカイブごとに報告しますが、まだ復号できません。\n• sysscn/AfterInit.tjsがある場合は小さなラッパーに置き換えます（元のファイルはAfterInit_k2orig.tjsとして保持）。ラッパーは次を行います：メニューのエラー（resetSysArgRadioMenuParent、\"Not a function or invalid method/property type\"）を記録してスキップ、WIN32Dialogの定数（MB_YESNO、IDYESなど）と「はい」/OKを返すmessageBoxを提供、registerHotKey / unregisterHotKeyを常に成功させる、グローバルなSystemActionが無ければ作成（ログに記録）、Kirikiroid2にないScripts.loadDataPack、saveDataPack、makeDataPackDigestを提供。\n• パック済みデータファイル（.pbd、「TJS/ns0」形式と、先にChaCha + BLAKE2s + LZ4で復号する暗号化版「TJS/4s0」）は「<名前>.pbd.k2.tjs」というTJSコピーに変換されます。ゲームフォルダ内の単独ファイルも対象です。元のフォルダにコピーし戻してください。\n• スクリプトがまだ要求するWindowsプラグイン（.dll/.tpm）はレポートに表示されます。\n• 結果をゲームフォルダにコピー（上書き）してから、Kirikiroid2で開いてください。元のファイルのバックアップを残してください。",
        "适用于无法在 Kirikiroid2 中运行的 KiriKiriZ 游戏。\n\n• 选择游戏文件夹（子文件夹也会处理）和输出文件夹。原文件不会被修改。\n• 每个 .xp3 会被解密并以同名的无加密 XP3 重新写入，然后用校验和验证。使用 Cxdec Hxv4 的归档（文件名为哈希，显示为随机字符）会被识别并按归档报告，但暂时无法解密。\n• 如果存在 sysscn/AfterInit.tjs，会被替换为一个小型包装脚本（原脚本保存为 AfterInit_k2orig.tjs），它会：记录并跳过菜单错误（resetSysArgRadioMenuParent，\"Not a function or invalid method/property type\"）；为 WIN32Dialog 提供常量（MB_YESNO、IDYES 等）和回答“是”/确定的 messageBox；让 registerHotKey / unregisterHotKey 始终成功；在缺少全局 SystemAction 时创建它（写入日志）；并提供 Kirikiroid2 所缺少的 Scripts.loadDataPack、saveDataPack、makeDataPackDigest。\n• 打包的数据文件（.pbd，“TJS/ns0”格式及其加密变体“TJS/4s0”，后者先用 ChaCha + BLAKE2s + LZ4 解密）会转换为名为“<名称>.pbd.k2.tjs”的 TJS 副本，游戏文件夹中的零散文件也一样；请把它们复制回原文件夹。\n• 脚本仍请求的 Windows 插件（.dll/.tpm）会列在报告中。\n• 将结果复制到游戏文件夹（覆盖旧文件），然后在 Kirikiroid2 中打开。请保留原文件的备份。",
        "Kirikiroid2에서 실행되지 않는 KiriKiriZ 게임용입니다.\n\n• 게임 폴더(하위 폴더 포함)와 출력 폴더를 선택합니다. 원본 파일은 변경되지 않습니다.\n• 각 .xp3를 복호화해 같은 이름의 암호 없는 XP3로 다시 쓰고 체크섬으로 검증합니다. Cxdec Hxv4(파일 이름이 해시라서 무작위 문자로 보임)를 쓰는 아카이브는 인식해 아카이브별로 보고하지만 아직 복호화할 수 없습니다.\n• sysscn/AfterInit.tjs가 있으면 작은 래퍼로 교체합니다(원본은 AfterInit_k2orig.tjs로 보관). 래퍼는 메뉴 오류(resetSysArgRadioMenuParent, \"Not a function or invalid method/property type\")를 기록하고 건너뛰고, WIN32Dialog 상수(MB_YESNO, IDYES 등)와 예/확인으로 답하는 messageBox를 제공하고, registerHotKey / unregisterHotKey가 항상 성공하게 하고, 전역 SystemAction이 없으면 만들며(로그에 기록), Kirikiroid2에 없는 Scripts.loadDataPack, saveDataPack, makeDataPackDigest를 제공합니다.\n• 묶인 데이터 파일(.pbd, \"TJS/ns0\" 형식과 먼저 ChaCha + BLAKE2s + LZ4로 복호화하는 암호화 변형 \"TJS/4s0\")은 \"<이름>.pbd.k2.tjs\"라는 TJS 사본으로 변환됩니다. 게임 폴더의 개별 파일도 마찬가지이며, 원래 폴더로 복사해 넣으세요.\n• 스크립트가 아직 요청하는 Windows 플러그인(.dll/.tpm)은 보고서에 표시됩니다.\n• 결과를 게임 폴더에 복사(덮어쓰기)한 뒤 Kirikiroid2에서 여세요. 원본 파일은 백업해 두세요.",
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
