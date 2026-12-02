package com.furuarc.i18n.data

/** Translation data for JA/ZH/KO, part 1 (English | Japanese | Chinese | Korean). Split so each constant stays under 64 KB. */
internal object TrDataPart1 {
    const val T0 = """
/** Translation data for JA/ZH/KO (English | Japanese | Chinese | Korean). Split so each constant stays under 64 KB. */
/** Translation data for JA/ZH/KO (English | Japanese | Chinese | Korean). Split so each constant stays under 64 KB. */
File Inspection | ファイル検査 | 文件检查 | 파일 검사
File & Folder Inspector | ファイル・フォルダー検査 | 文件与文件夹检查器 | 파일 및 폴더 검사기
Format Test | フォーマットテスト | 格式测试 | 포맷 테스트
Start test | テストを開始 | 开始测试 | 테스트 시작
Run again | もう一度実行 | 重新运行 | 다시 실행
Stop | 停止 | 停止 | 중지
Testing {0}/{1}: {2}… | テスト中 {0}/{1}: {2}… | 正在测试 {0}/{1}：{2}… | 테스트 중 {0}/{1}: {2}…
{0} passed · {1} warnings · {2} failed · {3} skipped | {0} 件合格 · {1} 件警告 · {2} 件失敗 · {3} 件スキップ | 通过 {0} · 警告 {1} · 失败 {2} · 跳过 {3} | 통과 {0} · 경고 {1} · 실패 {2} · 건너뜀 {3}
ALL PASSED | すべて合格 | 全部通过 | 모두 통과
Stopped before finishing | 完了前に停止しました | 未完成即已停止 | 끝나기 전에 중지되었습니다
Format Test Report | フォーマットテストレポート | 格式测试报告 | 포맷 테스트 보고서
{0} files · {1} KB · {2} ms | {0} ファイル · {1} KB · {2} ms | {0} 个文件 · {1} KB · {2} 毫秒 | 파일 {0}개 · {1} KB · {2} ms
Failed: {0} | 失敗: {0} | 失败：{0} | 실패: {0}
Different number of files: expected {0}, got {1} ({2}) | ファイル数が異なります: 期待 {0}、結果 {1} ({2}) | 文件数量不同：应为 {0}，实际 {1}（{2}） | 파일 수가 다릅니다: 예상 {0}, 결과 {1} ({2})
File did not come back after unpacking: {0} | 展開後にファイルが戻りませんでした: {0} | 解包后找不到文件：{0} | 풀고 난 뒤 파일이 없습니다: {0}
File content differs after unpacking: {0} | 展開後にファイルの内容が異なります: {0} | 解包后文件内容不同：{0} | 푼 뒤 파일 내용이 다릅니다: {0}
Passed, but automatic detection picks {0} | 合格ですが、自動判別は {0} を選びます | 已通过，但自动识别选择了 {0} | 통과했지만 자동 감지가 {0}을(를) 선택합니다
Passed, but automatic detection does not recognise this archive | 合格ですが、自動判別がこのアーカイブを認識しません | 已通过，但自动识别无法识别此压缩包 | 통과했지만 자동 감지가 이 아카이브를 인식하지 못합니다
Skipped: needs files from a real game (an index file or the unpacked original archive) | スキップ: 実際のゲームのファイル(インデックスファイルまたは展開した元のアーカイブ)が必要です | 已跳过：需要真实游戏的文件（索引文件或解包后的原始压缩包） | 건너뜀: 실제 게임의 파일(인덱스 파일 또는 원본 아카이브를 푼 결과)이 필요합니다
Support Tools > File & Folder Inspector > Format Test | サポートツール > ファイル・フォルダー検査 > フォーマットテスト | 支持工具 > 文件与文件夹检查器 > 格式测试 | 지원 도구 > 파일 및 폴더 검사기 > 포맷 테스트
Tests whether packing and unpacking work for a format with your own real archive.\n• Choose Engine (Format) in the dropdown (VN engines first, then RPGM XP, VX and VX Ace; formats that cannot be packed yet are not listed), then upload an archive of that engine. The file must be exactly the chosen format; otherwise a red error appears. From File Inspection, the Test this format button fills in both.\n• Once it matches, two collapsible sections appear: Unpack Archive (the unpack settings of that format, the files to test, and the maximum size of the extracted file in KB or MB) and Pack Archive (the pack settings of that format).\n• Files to test: one random file (or the file whose name you type), several random files, all files up to the size limit, or all files followed by a byte-for-byte comparison with the original archive. The random seed is shown in the results; enter it in the Seed field to repeat the same test.\n• Tap Start test. The app extracts the chosen files, packs them into a new archive, unpacks that new archive and compares it with your original: file content (SHA-256), header, format detection and size. In the byte-for-byte mode, the result shows whether the archive is identical or where the first difference lies (header/index or the data of a file; a difference is not always wrong, for example when the format stores a time).\n• There is no output folder; the result is recorded in Format test results and can be copied or exported to .txt. Save samples to a folder keeps the extracted files, the new archive and the report for analysis.\n• ✓ passed, ! passed with warnings, ✕ failed with the reason.\n• In the normal modes the new archive holds only the tested files (a format that needs at least 2 files uses 2), so its size differs from the original. A real game may still reject an archive if its engine needs a key or a special layout. | 自分の実際のアーカイブで、形式のパックと展開が動くかをテストします。\n• ドロップダウンでエンジン（形式）を選びます（VNエンジンが先、その後にRPGM XP、VX、VX Ace。まだパックできない形式は表示されません）。次にそのエンジンのアーカイブをアップロードします。ファイルは選んだ形式と完全に同じでなければならず、違う場合は赤いエラーが表示されます。ファイル検査のこの形式をテストボタンからは両方が自動で入力されます。\n• 一致すると、開閉できる2つのセクションが表示されます: アーカイブを展開（その形式の展開設定、テストするファイル、KBまたはMBで指定する展開ファイルの最大サイズ）とアーカイブをパック（その形式のパック設定）。\n• テストするファイル: ランダムな1ファイル（または入力した名前のファイル）、複数のランダムなファイル、サイズ上限までのすべてのファイル、またはすべてのファイルを元のアーカイブとバイト単位で比較。ランダムシードは結果に表示され、シード欄に入力すると同じテストを繰り返せます。\n• テスト開始をタップします。アプリは選ばれたファイルを取り出し、新しいアーカイブにパックし、それを展開して元のアーカイブと比較します（ファイル内容のSHA-256、ヘッダー、形式検出、サイズ）。バイト単位のモードでは、アーカイブが同一か、最初の違いがどこか（ヘッダー/インデックスまたは特定ファイルのデータ）が表示されます。違いが必ずしも誤りとは限りません（例: 形式が時刻を保存する場合）。\n• 出力フォルダーはなく、結果はフォーマットテストの結果に記録され、コピーまたは.txtにエクスポートできます。サンプルをフォルダーに保存で、展開したファイル、新しいアーカイブ、レポートを保存できます。\n• ✓ 合格、! 警告あり、✕ 失敗（理由付き）。\n• 通常モードでは新しいアーカイブにはテストしたファイルだけが入る（2ファイル以上必要な形式は2ファイル）ため、サイズは元と異なります。エンジンが鍵や特別なレイアウトを必要とする場合、実際のゲームはアーカイブを拒否することがあります。 | 用你自己的真实压缩包测试某个格式的打包和解包是否正常。\n• 在下拉菜单中选择引擎（格式）（先是 VN 引擎，然后是 RPGM XP、VX 和 VX Ace；尚不能打包的格式不会列出），然后上传该引擎的压缩包。文件必须与所选格式完全一致，否则会显示红色错误。在文件检查中点击测试此格式按钮，会自动填好这两项。\n• 匹配后会出现两个可展开的部分：解包压缩包（该格式的解包设置、测试的文件，以及以 KB 或 MB 为单位的提取文件最大大小）和打包压缩包（该格式的打包设置）。\n• 测试的文件：1 个随机文件（或你输入名称的文件）、多个随机文件、不超过大小限制的所有文件，或所有文件并与原压缩包逐字节比较。随机种子会显示在结果中；在种子栏输入它即可重复相同的测试。\n• 点击开始测试。应用会提取所选文件，打包成新压缩包，再解包并与原压缩包比较：文件内容（SHA-256）、头部、格式检测和大小。在逐字节模式下，结果会显示压缩包是否相同，或第一处差异在哪里（头部/索引或某个文件的数据）；差异不一定是错误，例如格式保存了时间。\n• 没有输出文件夹，结果记录在格式测试结果中，可复制或导出为 .txt。将样本保存到文件夹会保存提取的文件、新压缩包和报告，便于分析。\n• ✓ 通过，! 有警告，✕ 失败并附原因。\n• 在普通模式下，新压缩包只包含被测试的文件（至少需要 2 个文件的格式会用 2 个），因此大小与原压缩包不同。如果引擎需要密钥或特殊布局，真实游戏仍可能拒绝该压缩包。 | 내가 가진 실제 아카이브로 형식의 묶기와 풀기가 동작하는지 테스트합니다.\n• 드롭다운에서 엔진(형식)을 고르세요(VN 엔진이 먼저, 그다음 RPGM XP, VX, VX Ace. 아직 묶을 수 없는 형식은 목록에 없어요). 그리고 그 엔진의 아카이브를 올리세요. 파일은 고른 형식과 정확히 같아야 하며, 다르면 빨간 오류가 표시돼요. 파일 검사의 이 형식 테스트 버튼을 누르면 둘 다 자동으로 채워져요.\n• 일치하면 펼칠 수 있는 두 부분이 나타나요: 아카이브 풀기(그 형식의 풀기 설정, 테스트할 파일, KB 또는 MB로 정하는 추출 파일의 최대 크기)와 아카이브 묶기(그 형식의 묶기 설정).\n• 테스트할 파일: 무작위 파일 1개(또는 직접 입력한 이름의 파일), 무작위 파일 여러 개, 크기 한도까지의 모든 파일, 또는 모든 파일을 원본 아카이브와 바이트 단위로 비교. 무작위 시드는 결과에 표시되며, 시드 칸에 입력하면 같은 테스트를 반복할 수 있어요.\n• 테스트 시작을 누르세요. 앱이 선택된 파일을 꺼내 새 아카이브로 묶고, 그 새 아카이브를 풀어 원본과 비교해요(파일 내용 SHA-256, 헤더, 형식 감지, 크기). 바이트 단위 모드에서는 아카이브가 같은지, 첫 차이가 어디인지(헤더/인덱스 또는 특정 파일의 데이터)가 표시돼요. 차이가 항상 오류는 아니에요(예: 형식이 시간을 저장하는 경우).\n• 출력 폴더는 없고 결과는 포맷 테스트 결과에 기록되며 복사하거나 .txt로 내보낼 수 있어요. 샘플을 폴더에 저장은 추출한 파일, 새 아카이브, 보고서를 분석용으로 저장해요.\n• ✓ 통과, ! 경고, ✕ 실패(이유 포함).\n• 일반 모드에서는 새 아카이브에 테스트한 파일만 들어 있어(2개 이상 필요한 형식은 2개) 크기가 원본과 달라요. 엔진이 키나 특별한 구조를 요구하면 실제 게임은 아카이브를 거부할 수 있어요.
Inspect, compare and scan archives, scripts, folders and translations | アーカイブ、スクリプト、フォルダ、翻訳を検査・比較・スキャンします | 检查、比较和扫描压缩包、脚本、文件夹及翻译 | 아카이브, 스크립트, 폴더, 번역을 검사, 비교, 스캔해요
Format, checksum, corrupt files, encryption and wrong code in one file | 1つのファイルの形式、チェックサム、破損、暗号化、不正なコードを確認します | 检查单个文件的格式、校验和、损坏、加密及错误代码 | 파일 하나의 형식, 체크섬, 손상, 암호화, 잘못된 코드를 확인해요
Folder Inspection | フォルダ検査 | 文件夹检查 | 폴더 검사
Inspect every archive and script in a folder at once | フォルダ内のすべてのアーカイブとスクリプトを一括で検査します | 一次性检查文件夹中的所有压缩包和脚本 | 폴더 안의 모든 아카이브와 스크립트를 한 번에 검사해요
Compare Files | ファイル比較 | 文件比较 | 파일 비교
Compare two archives, scripts or translation files | 2つのアーカイブ、スクリプト、翻訳ファイルを比較します | 比较两个压缩包、脚本或翻译文件 | 아카이브, 스크립트, 번역 파일 두 개를 비교해요
Translation Scan | 翻訳スキャン | 翻译扫描 | 번역 스캔
Check control codes, long lines, empty entries and inconsistent translations | 制御コード、長すぎる行、空の項目、不一致の翻訳を確認します | 检查控制码、过长的行、空条目及不一致的翻译 | 제어 코드, 긴 줄, 빈 항목, 일관되지 않은 번역을 확인해요
HEALTHY | 正常 | 正常 | 정상
WARNINGS | 警告 | 警告 | 경고
PROBLEMS FOUND | 問題あり | 发现问题 | 문제 발견
Unpack this archive | このアーカイブを展開 | 解包此压缩包 | 이 아카이브 풀기
Match with a hash from the source | 配布元のハッシュと照合 | 与来源提供的哈希比对 | 출처의 해시와 대조
Paste a CRC32, MD5 or SHA-256 | CRC32、MD5、SHA-256を貼り付け | 粘贴 CRC32、MD5 或 SHA-256 | CRC32, MD5 또는 SHA-256 붙여넣기
✕ Does not match this file's CRC32, MD5 or SHA-256 | ✕ このファイルのCRC32、MD5、SHA-256と一致しません | ✕ 与此文件的 CRC32、MD5 或 SHA-256 不匹配 | ✕ 이 파일의 CRC32, MD5, SHA-256과 일치하지 않아요
Unusual hash length (CRC32 = 8, MD5 = 32, SHA-256 = 64 characters). | ハッシュの長さが不正です(CRC32 = 8、MD5 = 32、SHA-256 = 64文字)。 | 哈希长度异常(CRC32 = 8、MD5 = 32、SHA-256 = 64 个字符)。 | 해시 길이가 올바르지 않아요(CRC32 = 8, MD5 = 32, SHA-256 = 64자).
Copy report | レポートをコピー | 复制报告 | 보고서 복사
Export .txt | .txtで書き出し | 导出 .txt | .txt 내보내기
Report copied | レポートをコピーしました | 报告已复制 | 보고서를 복사했어요
Report saved | レポートを保存しました | 报告已保存 | 보고서를 저장했어요
Could not save the report | レポートを保存できませんでした | 无法保存报告 | 보고서를 저장하지 못했어요
Folder to inspect | 検査するフォルダ | 要检查的文件夹 | 검사할 폴더
Pick a game folder. Every archive and script inside is checked (index/file start only, so it is fast). Plain image, audio and video files are skipped. | ゲームフォルダを選択してください。内部のすべてのアーカイブとスクリプトを検査します(インデックス/ファイル先頭のみのため高速です)。通常の画像、音声、動画ファイルはスキップされます。 | 请选择游戏文件夹。将检查其中所有压缩包和脚本(仅检查索引/文件开头,因此速度很快)。普通的图片、音频和视频文件会被跳过。 | 게임 폴더를 선택하세요. 안에 있는 모든 아카이브와 스크립트를 검사해요(인덱스/파일 시작 부분만 확인하므로 빨라요). 일반 이미지, 오디오, 비디오 파일은 건너뛰어요.
Folder contents | フォルダの内容 | 文件夹内容 | 폴더 내용
Summary | 概要 | 摘要 | 요약
Search files (name, type or note) | ファイルを検索(名前、種類、メモ) | 搜索文件(名称、类型或备注) | 파일 검색(이름, 유형, 메모)
Largest files | サイズの大きいファイル | 最大的文件 | 용량이 큰 파일
Top extensions | 主な拡張子 | 常见扩展名 | 주요 확장자
Detected game engine | 検出されたゲームエンジン | 检测到的游戏引擎 | 감지된 게임 엔진
This folder contains files from several engines | このフォルダには複数のエンジンのファイルが含まれています | 此文件夹包含多个引擎的文件 | 이 폴더에 여러 엔진의 파일이 들어 있어요
No game engine recognised from the file names | ファイル名からゲームエンジンを特定できませんでした | 无法根据文件名识别游戏引擎 | 파일 이름으로 게임 엔진을 인식하지 못했어요
Engines are recognised from file names/extensions and readable archive formats; common extensions can be misleading. | エンジンはファイル名/拡張子と読み取り可能なアーカイブ形式から判別します。一般的な拡張子は誤認の原因になることがあります。 | 引擎根据文件名/扩展名和可读取的压缩包格式识别;常见扩展名可能会造成误判。 | 엔진은 파일 이름/확장자와 읽을 수 있는 아카이브 형식으로 인식해요. 흔한 확장자는 잘못 인식될 수 있어요.
All | すべて | 全部 | 전체
No files match the filter. | フィルターに一致するファイルがありません。 | 没有符合筛选条件的文件。 | 필터와 일치하는 파일이 없어요.
Tap a file to see its full result. | ファイルをタップすると詳細結果を表示します。 | 点按文件可查看完整结果。 | 파일을 탭하면 전체 결과를 볼 수 있어요.
File A (old) | ファイルA(旧) | 文件 A(旧) | 파일 A(이전)
File B (new) | ファイルB(新) | 文件 B(新) | 파일 B(새 파일)
Compare | 比較 | 比较 | 비교
Pick two files of the same kind: two archives, two scripts/text files, or two translation files (CSV/TXT/JSON). | 同じ種類のファイルを2つ選択してください(アーカイブ2つ、スクリプト/テキスト2つ、または翻訳ファイル2つ(CSV/TXT/JSON))。 | 请选择两个同类文件:两个压缩包、两个脚本/文本文件,或两个翻译文件(CSV/TXT/JSON)。 | 같은 종류의 파일 두 개를 선택하세요. 아카이브 두 개, 스크립트/텍스트 파일 두 개 또는 번역 파일 두 개(CSV/TXT/JSON)예요.
Fast | 高速 | 快速 | 빠르게
Thorough | 詳細 | 精确 | 정밀하게
Fast: compares file names and sizes inside archives. Thorough: also compares the content of same-size files (slower). | 高速: アーカイブ内のファイル名とサイズを比較します。詳細: 同じサイズのファイルは内容も比較します(低速)。 | 快速:比较压缩包内的文件名和大小。精确:还会比较大小相同文件的内容(较慢)。 | 빠르게: 아카이브 안의 파일 이름과 크기를 비교해요. 정밀하게: 크기가 같은 파일은 내용도 비교해요(느려요).
Added | 追加 | 新增 | 추가됨
Changed | 変更 | 已更改 | 변경됨
Removed | 削除 | 已删除 | 삭제됨
Same | 同一 | 相同 | 동일
Original changed | 原文が変更 | 原文已更改 | 원문 변경됨
Translation changed | 翻訳が変更 | 译文已更改 | 번역 변경됨
✓ Both files are identical | ✓ 2つのファイルは同一です | ✓ 两个文件完全相同 | ✓ 두 파일이 동일해요
✕ The files differ | ✕ ファイルが異なります | ✕ 文件不同 | ✕ 파일이 서로 달라요
The text comparison counts added/removed lines without regard to line order. | テキスト比較では、行の順序に関係なく追加/削除された行を数えます。 | 文本比较统计新增/删除的行数,不考虑行的顺序。 | 텍스트 비교는 줄 순서와 상관없이 추가/삭제된 줄을 세어요.
Lines added in B | Bで追加された行 | B 中新增的行 | B에서 추가된 줄
Lines removed from A | Aから削除された行 | A 中被删除的行 | A에서 삭제된 줄
Differences | 差分 | 差异 | 차이점
Search… | 検索… | 搜索… | 검색…
Translation file (CSV/TXT/JSON) | 翻訳ファイル(CSV/TXT/JSON) | 翻译文件(CSV/TXT/JSON) | 번역 파일(CSV/TXT/JSON)
Pick a translation export made by FuruArc (RPGM or VN). | FuruArcで書き出した翻訳ファイル(RPGMまたはVN)を選択してください。 | 请选择由 FuruArc 导出的翻译文件(RPGM 或 VN)。 | FuruArc에서 내보낸 번역 파일(RPGM 또는 VN)을 선택하세요.
Line length limit (characters) | 行の長さの上限(文字数) | 行长度上限(字符数) | 줄 길이 제한(글자 수)
Total entries | 総項目数 | 条目总数 | 전체 항목 수
Filled | 入力済み | 已填写 | 입력됨
Empty | 空 | 为空 | 비어 있음
Same as original | 原文と同じ | 与原文相同 | 원문과 동일
Control codes differ | 制御コードが不一致 | 控制码不一致 | 제어 코드 불일치
Lines too long | 長すぎる行 | 行过长 | 너무 긴 줄
Inconsistent | 不一致 | 不一致 | 일관성 없음
Same original text but different translations. | 同じ原文に対して異なる翻訳があります。 | 原文相同但译文不同。 | 원문은 같은데 번역이 달라요.
Longest line | 最長行 | 最长行 | 가장 긴 줄
Duplicate keys (file+path) | 重複キー(ファイル+パス) | 重复键(文件+路径) | 중복 키(파일+경로)
Showing | 表示中 | 显示 | 표시 중
Original | 原文 | 原文 | 원문
Translation | 翻訳 | 译文 | 번역
File Cutter | ファイルカッター | 文件截取 | 파일 자르기
Take the start, middle or end of a large file as a small file, e.g. to send as a sample | 大きなファイルの先頭・中間・末尾を小さなファイルとして切り出します(サンプル送付用など) | 截取大文件的开头、中间或结尾生成小文件,例如用于发送样本 | 큰 파일의 시작, 중간, 끝 부분을 작은 파일로 잘라내요(샘플 전송용 등)
Source file | 元ファイル | 源文件 | 원본 파일
Part to take | 切り出す部分 | 截取部分 | 가져올 부분
Start | 先頭 | 开头 | 시작
End | 末尾 | 结尾 | 끝
Part size | 部分サイズ | 截取大小 | 부분 크기
Amount | 量 | 数量 | 크기
An archive index is usually at the start of the file (sometimes at the end). 1-2 MB from the start is usually enough to analyse the structure. | アーカイブのインデックスは通常ファイルの先頭にあります(末尾の場合もあります)。構造の解析には先頭の1~2 MBで通常は十分です。 | 压缩包索引通常位于文件开头(有时在结尾)。通常取开头的 1-2 MB 就足以分析结构。 | 아카이브 인덱스는 보통 파일 시작 부분에 있어요(끝에 있을 때도 있어요). 구조를 분석하려면 보통 시작 부분 1-2 MB면 충분해요.
Output file name | 出力ファイル名 | 输出文件名 | 출력 파일 이름
Output Folder | 出力フォルダ | 输出文件夹 | 출력 폴더
Cut File | ファイルを切り出す | 截取文件 | 파일 자르기
Pick the source file first. | 先に元ファイルを選択してください。 | 请先选择源文件。 | 먼저 원본 파일을 선택하세요.
Cutting… | 切り出し中… | 正在截取… | 자르는 중…
Key Finder | キー検出 | 密钥查找 | 키 찾기
Find the encryption key in a game folder and the files that use it | ゲームフォルダから暗号化キーと、それを使用しているファイルを検出します | 在游戏文件夹中查找加密密钥及使用该密钥的文件 | 게임 폴더에서 암호화 키와 그 키를 사용하는 파일을 찾아요
Pick the game folder and press Analyze. The app scans the whole folder, looks for the encryption key and shows which files are encrypted with it. Everything runs offline. | ゲームフォルダを選択して「解析」を押してください。フォルダ全体をスキャンして暗号化キーを探し、そのキーで暗号化されたファイルを表示します。すべてオフラインで動作します。 | 请选择游戏文件夹并点按“分析”。应用会扫描整个文件夹,查找加密密钥,并显示使用该密钥加密的文件。全程离线运行。 | 게임 폴더를 선택하고 '분석'을 누르세요. 앱이 폴더 전체를 스캔해서 암호화 키를 찾고, 그 키로 암호화된 파일을 보여줘요. 모든 작업은 오프라인으로 실행돼요.
Analyze | 解析 | 分析 | 분석
Looking for | 検索対象 | 查找目标 | 찾는 대상
All supported engines | 対応するすべてのエンジン | 所有支持的引擎 | 지원되는 모든 엔진
No key could be found. | キーが見つかりませんでした。 | 未找到密钥。 | 키를 찾지 못했어요.
Verified | 検証済み | 已验证 | 검증됨
Candidate | 候補 | 候选 | 후보
Key | キー | 密钥 | 키
Found in | 検出場所 | 发现于 | 발견 위치
Copy key | キーをコピー | 复制密钥 | 키 복사
Key copied | キーをコピーしました | 密钥已复制 | 키를 복사했어요
Notes | メモ | 备注 | 메모
Paste this key into the Key option when Unpack/Pack asks for it. | 展開/パックでキーの入力を求められたら、このキーを「キー」オプションに貼り付けてください。 | 当解包/打包要求输入密钥时,请将此密钥粘贴到“密钥”选项中。 | 풀기/묶기에서 키를 요청하면 이 키를 '키' 옵션에 붙여넣으세요.
✓ Nothing found in this category. | ✓ このカテゴリには該当なしです。 | ✓ 此类别中没有发现任何内容。 | ✓ 이 카테고리에서는 아무것도 발견되지 않았어요.
File Toolkit | ファイルツールキット | 文件工具箱 | 파일 도구함
Cut, split, join and batch-rename files | ファイルの切り出し、分割、結合、一括リネーム | 截取、分割、合并和批量重命名文件 | 파일 자르기, 나누기, 합치기, 일괄 이름 변경
Source file | 元ファイル | 源文件 | 원본 파일
Output Folder | 出力フォルダ | 输出文件夹 | 출력 폴더
Pick the source file first. | 先に元ファイルを選択してください。 | 请先选择源文件。 | 먼저 원본 파일을 선택하세요.
Pick the Output Folder first. | 先に出力フォルダを選択してください。 | 请先选择输出文件夹。 | 먼저 출력 폴더를 선택하세요.
File Splitter | ファイル分割 | 文件分割 | 파일 나누기
Split a large file into numbered parts (.001, .002, …) | 大きなファイルを連番のパーツ(.001、.002、…)に分割します | 将大文件分割为带编号的分卷(.001、.002、…) | 큰 파일을 번호가 붙은 조각(.001, .002, …)으로 나눠요
Split by | 分割方法 | 分割方式 | 나누는 기준
By size | サイズで分割 | 按大小 | 크기별
By part count | パーツ数で分割 | 按分卷数 | 조각 수별
Size of each part | 各パーツのサイズ | 每个分卷的大小 | 조각당 크기
Number of parts | パーツ数 | 分卷数量 | 조각 수
Part base name | パーツのベース名 | 分卷基础名称 | 조각 기본 이름
Split File | ファイルを分割 | 分割文件 | 파일 나누기
Splitting… | 分割中… | 正在分割… | 나누는 중…
The part size is not smaller than the file, so the result is a single part. | パーツサイズがファイル以上のため、結果は1つのパーツになります。 | 分卷大小不小于文件大小,因此结果只有一个分卷。 | 조각 크기가 파일 크기보다 작지 않아서 결과는 조각 하나가 돼요.
The source file is empty. | 元ファイルが空です。 | 源文件为空。 | 원본 파일이 비어 있어요.
The source file stopped being readable before the end. | 元ファイルが途中で読み取れなくなりました。 | 源文件在读取到末尾之前中断了。 | 원본 파일을 끝까지 읽기 전에 읽을 수 없게 됐어요.
File Joiner | ファイル結合 | 文件合并 | 파일 합치기
Join numbered parts (.001, .002, …) back into one file | 連番のパーツ(.001、.002、…)を1つのファイルに結合します | 将带编号的分卷(.001、.002、…)合并回一个文件 | 번호가 붙은 조각(.001, .002, …)을 하나의 파일로 합쳐요
File parts | ファイルパーツ | 文件分卷 | 파일 조각
Output file name | 出力ファイル名 | 输出文件名 | 출력 파일 이름
Join Files | ファイルを結合 | 合并文件 | 파일 합치기
Joining… | 結合中… | 正在合并… | 합치는 중…
Pick at least 2 parts. | 2つ以上のパーツを選択してください。 | 请至少选择 2 个分卷。 | 조각을 2개 이상 선택하세요.
Warning: the sequence does not start at .001, make sure no leading part is missing. | 警告: 連番が.001から始まっていません。先頭のパーツが欠けていないか確認してください。 | 警告:序号不是从 .001 开始,请确认没有缺少开头的分卷。 | 경고: 순서가 .001부터 시작하지 않아요. 앞부분 조각이 빠지지 않았는지 확인하세요.
Batch Rename | 一括リネーム | 批量重命名 | 일괄 이름 변경
Rename many files at once, with a preview before applying | 多数のファイルを一度にリネームします(適用前にプレビュー可能) | 一次性重命名多个文件,应用前可预览 | 많은 파일의 이름을 한 번에 바꿔요(적용 전 미리보기 가능)
Folder with the files | ファイルのあるフォルダ | 文件所在文件夹 | 파일이 있는 폴더
Pick a folder first. | 先にフォルダを選択してください。 | 请先选择文件夹。 | 먼저 폴더를 선택하세요.
Only extensions (optional) | 対象の拡張子(任意) | 仅限扩展名(可选) | 확장자 제한(선택)
Example: png, jpg. Leave empty for all files. | 例: png, jpg。空欄の場合はすべてのファイルが対象です。 | 例如:png, jpg。留空则处理所有文件。 | 예: png, jpg. 비워 두면 모든 파일이 대상이에요.
Find & Replace | 検索と置換 | 查找和替换 | 찾아 바꾸기
Number Pattern | 連番パターン | 编号模式 | 번호 패턴
Prefix/Suffix | 接頭辞/接尾辞 | 前缀/后缀 | 접두사/접미사
Fix Garbled Names | 文字化けした名前を修正 | 修复乱码文件名 | 깨진 이름 고치기
Find | 検索 | 查找 | 찾기
Replace with | 置換後 | 替换为 | 바꿀 내용
Match case | 大文字小文字を区別 | 区分大小写 | 대소문자 구분
Ignore case | 大文字小文字を区別しない | 忽略大小写 | 대소문자 무시
Name pattern | 名前パターン | 名称模式 | 이름 패턴
{nama} = original name without extension, {no} = sequence number (restarts in each folder). The file extension is always kept. | {nama} = 拡張子を除いた元の名前、{no} = 連番(フォルダごとにリセット)。拡張子は常に保持されます。 | {nama} = 不含扩展名的原文件名,{no} = 序号(每个文件夹重新开始)。扩展名始终保留。 | {nama} = 확장자를 뺀 원래 이름, {no} = 일련번호(폴더마다 다시 시작). 확장자는 항상 유지돼요.
Start at | 開始番号 | 起始编号 | 시작 번호
Digits | 桁数 | 位数 | 자릿수
Prefix | 接頭辞 | 前缀 | 접두사
Suffix (before extension) | 接尾辞(拡張子の前) | 后缀(扩展名之前) | 접미사(확장자 앞)
Keep case | 変更しない | 保持大小写 | 그대로 유지
lowercase | 小文字 | 小写 | 소문자
UPPERCASE | 大文字 | 大写 | 대문자
Preview | プレビュー | 预览 | 미리보기
Search file names in preview | プレビュー内のファイル名を検索 | 在预览中搜索文件名 | 미리보기에서 파일 이름 검색
No files match the search. | 検索に一致するファイルがありません。 | 没有符合搜索条件的文件。 | 검색과 일치하는 파일이 없어요.
No matching files in this folder. | このフォルダに該当するファイルがありません。 | 此文件夹中没有匹配的文件。 | 이 폴더에 일치하는 파일이 없어요.
Some names clash or are invalid (marked red). Change the settings so it can be applied. | 名前が重複しているか無効なものがあります(赤で表示)。適用できるよう設定を変更してください。 | 部分名称冲突或无效(标为红色)。请修改设置后再应用。 | 이름이 겹치거나 올바르지 않은 항목이 있어요(빨간색 표시). 적용할 수 있도록 설정을 바꿔 주세요.
Renaming… | リネーム中… | 正在重命名… | 이름 변경 중…
File names in the folder will change. When it finishes you can still revert with the Undo button. | フォルダ内のファイル名が変更されます。完了後も「元に戻す」ボタンで復元できます。 | 文件夹中的文件名将被更改。完成后仍可使用“撤销”按钮恢复。 | 폴더 안의 파일 이름이 바뀌어요. 완료 후에도 '실행 취소' 버튼으로 되돌릴 수 있어요.
Undo | 元に戻す | 撤销 | 실행 취소
Middle | 中間 | 中间 | 중간
Start offset | 開始オフセット | 起始偏移 | 시작 오프셋
The offset is beyond the end of the file. | オフセットがファイルの末尾を超えています。 | 偏移量超出了文件末尾。 | 오프셋이 파일 끝을 넘었어요.
Create checksum (.sha256) | チェックサムを作成(.sha256) | 创建校验和(.sha256) | 체크섬 만들기(.sha256)
No checksum | チェックサムなし | 无校验和 | 체크섬 없음
Or pick a folder with parts | またはパーツのあるフォルダを選択 | 或选择包含分卷的文件夹 | 또는 조각이 있는 폴더 선택
No numbered parts (.001, .002, …) in this folder. | このフォルダに連番のパーツ(.001、.002、…)がありません。 | 此文件夹中没有带编号的分卷(.001、.002、…)。 | 이 폴더에 번호가 붙은 조각(.001, .002, …)이 없어요.
Ready to join | 結合の準備完了 | 可以合并 | 합칠 준비 완료
not verified | 未検証 | 未验证 | 검증되지 않음
checksum matches | チェックサム一致 | 校验和匹配 | 체크섬 일치
whole-file checksum does NOT match | ファイル全体のチェックサムが一致しません | 整个文件的校验和不匹配 | 파일 전체 체크섬이 일치하지 않아요
checksum has no entry for these parts | チェックサムにこれらのパーツの項目がありません | 校验和中没有这些分卷的条目 | 체크섬에 이 조각들의 항목이 없어요
Rule | ルール | 规则 | 규칙
This folder only | このフォルダのみ | 仅此文件夹 | 이 폴더만
Include subfolders | サブフォルダを含む | 包含子文件夹 | 하위 폴더 포함
Names were wrongly read as | 誤って読み取られた文字コード | 名称被错误读取为 | 잘못 읽힌 인코딩
Should be encoding | 正しい文字コード | 应为编码 | 올바른 인코딩
Duplicate File Finder | 重複ファイル検出 | 重复文件查找 | 중복 파일 찾기
Find identical files in a folder and its subfolders | フォルダとサブフォルダ内の同一ファイルを検出します | 查找文件夹及其子文件夹中的相同文件 | 폴더와 하위 폴더에서 동일한 파일을 찾아요
Folder to scan | スキャンするフォルダ | 要扫描的文件夹 | 스캔할 폴더
Reading the folder… | フォルダを読み込み中… | 正在读取文件夹… | 폴더를 읽는 중…
No duplicate files in this folder. | このフォルダに重複ファイルはありません。 | 此文件夹中没有重复文件。 | 이 폴더에 중복 파일이 없어요.
Select all but one | 1つを残して全選択 | 保留一个,其余全选 | 하나만 남기고 모두 선택
Clear selection | 選択解除 | 清除选择 | 선택 해제
Selected files are deleted permanently and cannot be restored. At least one file stays in every group. | 選択したファイルは完全に削除され、復元できません。各グループに最低1つのファイルが残ります。 | 所选文件将被永久删除且无法恢复。每组至少会保留一个文件。 | 선택한 파일은 영구적으로 삭제되며 복원할 수 없어요. 각 그룹에 파일이 최소 하나는 남아요.
Hex Viewer | 16進ビューア | 十六进制查看器 | 헥스 뷰어
View raw file content by offset, search text or bytes | ファイルの生データをオフセット指定で表示し、テキストやバイト列を検索します | 按偏移量查看文件原始内容,可搜索文本或字节 | 파일의 원본 내용을 오프셋별로 보고 텍스트나 바이트를 검색해요
File | ファイル | 文件 | 파일
8 bytes/row | 1行8バイト | 每行 8 字节 | 행당 8바이트
16 bytes/row | 1行16バイト | 每行 16 字节 | 행당 16바이트
Go to offset (hex) | オフセットへ移動(16進) | 跳转到偏移量(十六进制) | 오프셋으로 이동(16진수)
Go | 移動 | 跳转 | 이동
Text or bytes to find | 検索するテキストまたはバイト列 | 要查找的文本或字节 | 찾을 텍스트 또는 바이트
UTF-8 text | UTF-8テキスト | UTF-8 文本 | UTF-8 텍스트
Shift-JIS text | Shift-JISテキスト | Shift-JIS 文本 | Shift-JIS 텍스트
Hex | 16進 | 十六进制 | 16진수
Find next | 次を検索 | 查找下一个 | 다음 찾기
Not found up to the end of the file. | ファイルの末尾まで見つかりませんでした。 | 直到文件末尾都未找到。 | 파일 끝까지 찾지 못했어요.
Invalid search (hex must have an even length, 64 bytes at most). | 検索条件が無効です(16進は偶数桁、最大64バイトまで)。 | 搜索无效(十六进制长度必须为偶数,最多 64 字节)。 | 검색이 올바르지 않아요(16진수는 짝수 길이여야 하며 최대 64바이트예요).
Invalid hex offset. | 16進オフセットが無効です。 | 十六进制偏移量无效。 | 16진수 오프셋이 올바르지 않아요.
Offsets and hex search use hexadecimal, e.g. search: 4D 5A 90. | オフセットと16進検索は16進数で指定します(例: 4D 5A 90)。 | 偏移量和十六进制搜索均使用十六进制,例如搜索:4D 5A 90。 | 오프셋과 16진수 검색은 16진수를 사용해요. 예: 4D 5A 90.
The file is empty. | ファイルが空です。 | 文件为空。 | 파일이 비어 있어요.
File Name Optimizer | ファイル名オプティマイザー | 文件名优化器 | 파일 이름 최적화
Rename files with special characters to safe names and update their references in the game | 特殊文字を含むファイル名を安全な名前に変更し、ゲーム内の参照も更新します | 将含特殊字符的文件重命名为安全名称,并更新游戏中的引用 | 특수 문자가 있는 파일을 안전한 이름으로 바꾸고 게임 내 참조도 함께 업데이트해요
Source Folder | 元フォルダ | 源文件夹 | 원본 폴더
Backup Folder (Optional) | バックアップフォルダ(任意) | 备份文件夹(可选) | 백업 폴더(선택)
Clear Backup Folder | バックアップフォルダをクリア | 清除备份文件夹 | 백업 폴더 지우기
Pick the Source Folder (the game folder) first. | 先に元フォルダ(ゲームフォルダ)を選択してください。 | 请先选择源文件夹(游戏文件夹)。 | 먼저 원본 폴더(게임 폴더)를 선택하세요.
Reading the folder… | フォルダを読み込み中… | 正在读取文件夹… | 폴더를 읽는 중…
File scope | 対象ファイル | 文件范围 | 파일 범위
All files with special characters | 特殊文字を含むすべてのファイル | 所有含特殊字符的文件 | 특수 문자가 있는 모든 파일
Only media assets with special characters | 特殊文字を含むメディアアセットのみ | 仅含特殊字符的媒体资源 | 특수 문자가 있는 미디어 에셋만
New name style | 新しい名前の形式 | 新名称样式 | 새 이름 스타일
Keep the ASCII part (戦闘BGM → BGM_001) | ASCII部分を残す(戦闘BGM → BGM_001) | 保留 ASCII 部分(戦闘BGM → BGM_001) | ASCII 부분 유지(戦闘BGM → BGM_001)
Number only (file_001) | 番号のみ(file_001) | 仅编号(file_001) | 번호만(file_001)
Include folder names | フォルダ名を含める | 包含文件夹名称 | 폴더 이름 포함
Include ASCII names with spaces or special marks | スペースや記号を含むASCII名も対象にする | 包含带空格或特殊符号的 ASCII 名称 | 공백이나 특수 기호가 있는 ASCII 이름도 포함
Reference replacement | 参照の置換 | 引用替换 | 참조 교체
Safe (whole name between quotes / slashes) | 安全(引用符/スラッシュで囲まれた名前全体) | 安全(引号/斜杠之间的完整名称) | 안전(따옴표/슬래시로 둘러싸인 전체 이름)
Wide (every occurrence of the name) | 広範囲(名前のすべての出現箇所) | 广泛(名称的每一处出现) | 넓게(이름이 나오는 모든 곳)
Fix reference letter case | 参照の大文字小文字を修正 | 修正引用的大小写 | 참조의 대소문자 수정
Text file extensions to check | 確認するテキストファイルの拡張子 | 要检查的文本文件扩展名 | 확인할 텍스트 파일 확장자
Comma separated. Files that are not UTF-8 or larger than 24 MB are skipped and reported. | カンマ区切り。UTF-8でないファイルや24 MBを超えるファイルはスキップされ、報告されます。 | 以逗号分隔。非 UTF-8 或大于 24 MB 的文件将被跳过并报告。 | 쉼표로 구분해요. UTF-8이 아니거나 24 MB보다 큰 파일은 건너뛰고 알려줘요.
Build Readiness Report | ビルド準備レポート | 构建就绪报告 | 빌드 준비 보고서
No name or format problems detected. | 名前や形式の問題は検出されませんでした。 | 未检测到名称或格式问题。 | 이름이나 형식 문제가 발견되지 않았어요.
Problem paths | 問題のあるパス | 有问题的路径 | 문제가 있는 경로
Scan and Preview | スキャンしてプレビュー | 扫描并预览 | 스캔 및 미리보기
Planning new names… | 新しい名前を作成中… | 正在规划新名称… | 새 이름을 정하는 중…
Preview | プレビュー | 预览 | 미리보기
No names need to be changed with these settings. | この設定では変更が必要な名前はありません。 | 按当前设置,没有需要更改的名称。 | 이 설정으로는 바꿀 이름이 없어요.
No names will be renamed, but some references will get their letter case corrected. | 名前の変更はありませんが、一部の参照の大文字小文字が修正されます。 | 不会重命名任何名称,但部分引用的大小写将被修正。 | 이름은 바뀌지 않지만 일부 참조의 대소문자가 수정돼요.
Refill | 再入力 | 重新填充 | 다시 채우기
Checked files list | 確認したファイル一覧 | 已检查文件列表 | 확인한 파일 목록
Checked files | 確認したファイル | 已检查文件 | 확인한 파일
Changed text files | 変更されたテキストファイル | 已更改的文本文件 | 변경된 텍스트 파일
Files without references | 参照のないファイル | 无引用的文件 | 참조가 없는 파일
No files in this list. | この一覧にファイルはありません。 | 此列表中没有文件。 | 이 목록에 파일이 없어요.
List | 一覧 | 列表 | 목록
[Folder] | [フォルダ] | [文件夹] | [폴더]
Settings changed. Scan again to refresh the preview. | 設定が変更されました。プレビューを更新するには再スキャンしてください。 | 设置已更改。请重新扫描以刷新预览。 | 설정이 변경됐어요. 미리보기를 새로고침하려면 다시 스캔하세요.
Rename and Update References | リネームして参照を更新 | 重命名并更新引用 | 이름 변경 및 참조 업데이트
Continue | 続行 | 继续 | 계속
Continue without backup | バックアップなしで続行 | 不备份并继续 | 백업 없이 계속
Failed items | 失敗した項目 | 失败项目 | 실패한 항목
Change log saved in rename_mapping.json (Source Folder). | 変更ログはrename_mapping.json(元フォルダ内)に保存されました。 | 更改日志已保存到 rename_mapping.json(源文件夹中)。 | 변경 로그를 rename_mapping.json(원본 폴더)에 저장했어요.
Next step: compress assets for the APK with the Mixed Asset Converter. | 次のステップ: Mixed Asset ConverterでAPK用にアセットを圧縮します。 | 下一步:使用 Mixed Asset Converter 压缩 APK 用的资源。 | 다음 단계: Mixed Asset Converter로 APK용 에셋을 압축하세요.
Open Mixed Asset Converter | Mixed Asset Converterを開く | 打开 Mixed Asset Converter | Mixed Asset Converter 열기
Restore Original Names | 元の名前に戻す | 恢复原始名称 | 원래 이름으로 복원
Restore original names? | 元の名前に戻しますか? | 要恢复原始名称吗? | 원래 이름으로 복원할까요?
The last run in rename_mapping.json is reverted: references are restored by reverse replacement, then file and folder names are restored. Letter-case fixes are not reverted. | rename_mapping.jsonの最後の実行内容を元に戻します。参照を逆置換で復元した後、ファイル名とフォルダ名を復元します。大文字小文字の修正は元に戻りません。 | 将撤销 rename_mapping.json 中的最近一次运行:先通过反向替换恢复引用,再恢复文件和文件夹名称。大小写修正不会被撤销。 | rename_mapping.json의 마지막 실행 내용을 되돌려요. 역방향 교체로 참조를 복원한 뒤 파일 및 폴더 이름을 복원해요. 대소문자 수정은 되돌리지 않아요.
Restore | 復元 | 恢复 | 복원
rename_mapping.json not found or empty. | rename_mapping.jsonが見つからないか、空です。 | 未找到 rename_mapping.json 或文件为空。 | rename_mapping.json을 찾을 수 없거나 비어 있어요.
Media Asset Converter | メディアアセットコンバーター | 媒体资源转换器 | 미디어 에셋 변환기
Convert audio, image and video formats, and text encoding | 音声・画像・動画の形式とテキストエンコードを変換します | 转换音频、图片、视频格式及文本编码 | 오디오, 이미지, 동영상 형식과 텍스트 인코딩을 변환해요
Mixed Asset Converter | 混合アセットコンバーター | 混合资源转换器 | 혼합 에셋 변환기
Convert and compress audio, images and video together from one folder | 1つのフォルダ内の音声・画像・動画をまとめて変換・圧縮します | 一次性转换并压缩同一文件夹中的音频、图片和视频 | 한 폴더의 오디오, 이미지, 동영상을 한 번에 변환하고 압축해요
Copy unrecognized files as they are | 認識できないファイルはそのままコピー | 未识别的文件原样复制 | 인식되지 않는 파일은 그대로 복사
Skipped (switch off) | スキップ(オフ) | 已跳过(已关闭) | 건너뜀(꺼짐)
No files of this type in the folder | このフォルダにこの種類のファイルはありません | 此文件夹中没有该类型的文件 | 이 폴더에 해당 유형의 파일이 없어요
Enable at least one type (Audio, Images or Video) or copy unrecognized files. | 少なくとも1つの種類(音声・画像・動画)を有効にするか、認識できないファイルのコピーを有効にしてください。 | 请至少启用一种类型(音频、图片或视频),或启用复制未识别的文件。 | 유형(오디오, 이미지, 동영상)을 하나 이상 켜거나 인식되지 않는 파일 복사를 켜 주세요.
Image resolution | 画像の解像度 | 图片分辨率 | 이미지 해상도
RPG Maker MV/MZ (mixed) | RPGツクール MV/MZ(混合) | RPG Maker MV/MZ(混合) | RPG Maker MV/MZ(혼합)
Ren'Py (mixed) | Ren'Py(混合) | Ren'Py(混合) | Ren'Py(혼합)
Kirikiri (mixed) | 吉里吉里(混合) | Kirikiri(混合) | Kirikiri(혼합)
Audio Asset Converter | 音声アセットコンバーター | 音频资源转换器 | 오디오 에셋 변환기
Convert audio formats and compress with bitrate, sample rate, channels and volume | 音声形式を変換し、ビットレート・サンプリングレート・チャンネル・音量で圧縮します | 转换音频格式,并通过比特率、采样率、声道和音量进行压缩 | 오디오 형식을 변환하고 비트레이트, 샘플레이트, 채널, 볼륨으로 압축해요
Image Asset Converter | 画像アセットコンバーター | 图片资源转换器 | 이미지 에셋 변환기
Convert image formats and compress with quality, size and rotation | 画像形式を変換し、品質・サイズ・回転で圧縮します | 转换图片格式,并通过质量、尺寸和旋转进行压缩 | 이미지 형식을 변환하고 품질, 크기, 회전으로 압축해요
Video Asset Converter | 動画アセットコンバーター | 视频资源转换器 | 동영상 에셋 변환기
Convert video formats and compress with resolution, bitrate and frame rate | 動画形式を変換し、解像度・ビットレート・フレームレートで圧縮します | 转换视频格式,并通过分辨率、比特率和帧率进行压缩 | 동영상 형식을 변환하고 해상도, 비트레이트, 프레임 레이트로 압축해요
Text Encoding Converter | テキストエンコードコンバーター | 文本编码转换器 | 텍스트 인코딩 변환기
Convert text files between Shift-JIS/GBK/Big5 and UTF-8 | テキストファイルをShift-JIS/GBK/Big5とUTF-8の間で変換します | 在 Shift-JIS/GBK/Big5 与 UTF-8 之间转换文本文件 | 텍스트 파일을 Shift-JIS/GBK/Big5와 UTF-8 사이에서 변환해요
File | ファイル | 文件 | 파일
Folder | フォルダ | 文件夹 | 폴더
Source files (multiple allowed) | ソースファイル(複数可) | 源文件(可多选) | 원본 파일(여러 개 가능)
Source folder | ソースフォルダ | 源文件夹 | 원본 폴더
This folder only | このフォルダのみ | 仅此文件夹 | 이 폴더만
Include subfolders | サブフォルダを含める | 包含子文件夹 | 하위 폴더 포함
Scanning folder… | フォルダをスキャン中… | 正在扫描文件夹… | 폴더 검색 중…
No matching files in this folder. | このフォルダに一致するファイルはありません。 | 此文件夹中没有匹配的文件。 | 이 폴더에 일치하는 파일이 없어요.
Input format | 入力形式 | 输入格式 | 입력 형식
All Available Formats | すべての対応形式 | 所有可用格式 | 사용 가능한 모든 형식
The selected format is not available in the folder | 選択した形式はこのフォルダにありません | 所选格式在此文件夹中不可用 | 선택한 형식이 폴더에 없어요
If the folder contains files of different formats, change Input format to choose which files are converted. The subfolder structure is kept in the output folder. | フォルダに異なる形式のファイルがある場合は、入力形式を変更して変換するファイルを選択してください。サブフォルダ構造は出力フォルダでも維持されます。 | 如果文件夹中包含多种格式的文件,请更改输入格式来选择要转换的文件。子文件夹结构会保留在输出文件夹中。 | 폴더에 서로 다른 형식의 파일이 있으면 입력 형식을 바꿔 변환할 파일을 선택하세요. 하위 폴더 구조는 출력 폴더에 그대로 유지돼요.
Only extensions | 拡張子を指定 | 仅限扩展名 | 확장자 지정
Separate with commas. Required, so binary files are not touched. | カンマで区切ります。バイナリファイルを変更しないよう、入力が必須です。 | 用逗号分隔。为避免改动二进制文件,此项必填。 | 쉼표로 구분하세요. 바이너리 파일을 건드리지 않도록 필수 항목이에요.
Output folder | 出力フォルダ | 输出文件夹 | 출력 폴더
If the result file already exists | 変換後のファイルが既にある場合 | 如果结果文件已存在 | 결과 파일이 이미 있는 경우
Overwrite | 上書き | 覆盖 | 덮어쓰기
Skip | スキップ | 跳过 | 건너뛰기
Start Conversion | 変換を開始 | 开始转换 | 변환 시작
Pick an output folder first. | 先に出力フォルダを選択してください。 | 请先选择输出文件夹。 | 먼저 출력 폴더를 선택해 주세요.
Result | 結果 | 结果 | 결과
Cancelled by the user. | ユーザーによりキャンセルされました。 | 已被用户取消。 | 사용자가 취소했어요.
Finished. | 完了しました。 | 已完成。 | 완료되었어요.
Failures | 失敗 | 失败 | 실패
Follow Source | 元に合わせる | 与源相同 | 원본과 동일
Output format not available, please choose manually! | 出力形式を利用できません。手動で選択してください。 | 输出格式不可用,请手动选择! | 출력 형식을 사용할 수 없어요. 직접 선택해 주세요!
Quality | 品質 | 质量 | 품질
Size | サイズ | 大小 | 크기
Estimated size | 推定サイズ | 预估大小 | 예상 크기
The entered size exceeds the source file size! | 入力したサイズが元のファイルサイズを超えています。 | 输入的大小超过了源文件大小! | 입력한 크기가 원본 파일 크기를 초과해요!
A process is running, please cancel it first | 処理中です。先にキャンセルしてください | 有任务正在运行,请先取消 | 작업이 진행 중이에요. 먼저 취소해 주세요
Cancel the running conversion? Files already converted are kept; the file being processed is not written. | 実行中の変換をキャンセルしますか?変換済みのファイルは保持され、処理中のファイルは書き込まれません。 | 要取消正在进行的转换吗?已转换的文件会保留,正在处理的文件不会写入。 | 진행 중인 변환을 취소할까요? 이미 변환된 파일은 유지되고, 처리 중인 파일은 저장되지 않아요.
Discard larger results? | サイズが大きくなった結果を破棄しますか? | 要丢弃变大的结果吗? | 더 커진 결과를 버릴까요?
Yes, discard | はい、破棄する | 是,丢弃 | 예, 버리기
No | いいえ | 否 | 아니요
A process is running. Cancel it and go back? | 処理中です。キャンセルして戻りますか? | 有任务正在运行。要取消并返回吗? | 작업이 진행 중이에요. 취소하고 돌아갈까요?
Only compress if larger than | 次より大きい場合のみ圧縮 | 仅在大于以下大小时压缩 | 다음보다 클 때만 압축
File size limit (KB) | ファイルサイズ上限(KB) | 文件大小限制(KB) | 파일 크기 제한(KB)
Files equal to or smaller than this limit are not compressed (still converted if the format differs). | この上限以下のファイルは圧縮されません(形式が異なる場合は変換されます)。 | 小于或等于此限制的文件不会被压缩(格式不同时仍会转换)。 | 이 제한 이하의 파일은 압축하지 않아요(형식이 다르면 변환은 해요).
"""

    const val T1 = """
Rough estimate; the actual size may differ. | おおよその推定値です。実際のサイズは異なる場合があります。 | 仅为粗略估算,实际大小可能不同。 | 대략적인 추정치예요. 실제 크기와 다를 수 있어요.
Estimating time left… | 残り時間を推定中… | 正在估算剩余时间… | 남은 시간 계산 중…
unchanged (0%) | 変化なし(0%) | 无变化(0%) | 변화 없음(0%)
Output format | 出力形式 | 输出格式 | 출력 형식
Bitrate (kbps) | ビットレート(kbps) | 比特率(kbps) | 비트레이트(kbps)
Automatic | 自動 | 自动 | 자동
Sample rate | サンプリングレート | 采样率 | 샘플레이트
Keep source | 元のまま | 保持原样 | 원본 유지
Mono | モノラル | 单声道 | 모노
Stereo | ステレオ | 立体声 | 스테레오
Volume | 音量 | 音量 | 볼륨
Compress Audio | 音声を圧縮 | 压缩音频 | 오디오 압축
Quality: AAC/Opus/MP3/Vorbis bitrate is multiplied by the percentage (WAV and FLAC: lower sample rate). Size: bitrate is calculated from the target (WAV and FLAC: lower sample rate and channels; a FLAC result may end up smaller than the target). | 品質: AAC/Opus/MP3/Vorbisのビットレートに指定した割合を掛けます(WAVとFLACはサンプリングレートを下げます)。サイズ: 目標からビットレートを計算します(WAVとFLACはサンプリングレートとチャンネル数を下げます。FLACの結果は目標より小さくなる場合があります)。 | 质量:AAC/Opus/MP3/Vorbis 的比特率将乘以该百分比(WAV 和 FLAC:降低采样率)。大小:根据目标大小计算比特率(WAV 和 FLAC:降低采样率和声道数;FLAC 的结果可能比目标更小)。 | 품질: AAC/Opus/MP3/Vorbis 비트레이트에 해당 비율을 곱해요(WAV와 FLAC은 샘플레이트를 낮춰요). 크기: 목표 크기로 비트레이트를 계산해요(WAV와 FLAC은 샘플레이트와 채널 수를 낮춰요. FLAC 결과는 목표보다 작아질 수 있어요).
Compress Image | 画像を圧縮 | 压缩图片 | 이미지 압축
Quality: JPG/WEBP use the slider value as quality; PNG becomes a palette PNG (color count = slider × 256, transparency kept). Size: quality/color count is searched automatically until the result is near the target. | 品質: JPG/WEBPはスライダーの値を品質として使用します。PNGはパレットPNGになります(色数=スライダー×256、透明度は維持)。サイズ: 結果が目標に近づくまで品質/色数を自動で探索します。 | 质量:JPG/WEBP 将滑块值作为质量;PNG 会变为调色板 PNG(颜色数=滑块值×256,保留透明度)。大小:自动搜索质量/颜色数,直到结果接近目标大小。 | 품질: JPG/WEBP는 슬라이더 값을 품질로 사용하고, PNG는 팔레트 PNG가 돼요(색상 수 = 슬라이더 × 256, 투명도 유지). 크기: 결과가 목표에 가까워질 때까지 품질/색상 수를 자동으로 찾아요.
Quality (1-100) | 品質(1-100) | 质量(1-100) | 품질(1-100)
PNG and lossless WEBP ignore quality (always lossless). | PNGと可逆圧縮WEBPでは品質は無視されます(常に可逆)。 | PNG 和无损 WEBP 会忽略质量设置(始终无损)。 | PNG와 무손실 WEBP는 품질을 무시해요(항상 무손실).
Resolution | 解像度 | 分辨率 | 해상도
Original | オリジナル | 原始 | 원본
Percent | パーセント | 百分比 | 퍼센트
Scale | 拡大縮小 | 缩放 | 배율
Keep source aspect ratio | 元の縦横比を維持 | 保持原始宽高比 | 원본 가로세로 비율 유지
Rotate clockwise | 時計回りに回転 | 顺时针旋转 | 시계 방향 회전
Background for transparent images (JPG) | 透過画像の背景(JPG) | 透明图片的背景(JPG) | 투명 이미지의 배경(JPG)
White | 白 | 白色 | 흰색
Black | 黒 | 黑色 | 검은색
EXIF orientation is applied automatically. For animated GIFs only the first frame is used. | EXIFの向きは自動で適用されます。アニメーションGIFは最初のフレームのみ使用されます。 | 会自动应用 EXIF 方向信息。动画 GIF 仅使用第一帧。 | EXIF 방향이 자동으로 적용돼요. 애니메이션 GIF는 첫 프레임만 사용해요.
Resolution (shorter side) | 解像度(短辺) | 分辨率(短边) | 해상도(짧은 변)
Video bitrate (kbps) | 動画ビットレート(kbps) | 视频比特率(kbps) | 동영상 비트레이트(kbps)
Compress Video | 動画を圧縮 | 压缩视频 | 동영상 압축
Quality: the video bitrate is multiplied by the percentage. Size: the bitrate is calculated from the target and the Video Bitrate choice is ignored. | 品質: 動画ビットレートに指定した割合を掛けます。サイズ: 目標からビットレートを計算し、動画ビットレートの選択は無視されます。 | 质量:视频比特率将乘以该百分比。大小:根据目标大小计算比特率,并忽略视频比特率的选择。 | 품질: 동영상 비트레이트에 해당 비율을 곱해요. 크기: 목표 크기로 비트레이트를 계산하며 동영상 비트레이트 선택은 무시돼요.
Frame rate | フレームレート | 帧率 | 프레임 레이트
Keep | 維持 | 保持 | 유지
Remove | 削除 | 移除 | 제거
Direction | 方向 | 方向 | 방향
To UTF-8 | UTF-8へ | 转为 UTF-8 | UTF-8로
From UTF-8 | UTF-8から | 从 UTF-8 转换 | UTF-8에서
Source encoding | 変換元エンコード | 源编码 | 원본 인코딩
Target encoding | 変換先エンコード | 目标编码 | 대상 인코딩
UTF-8 BOM | UTF-8 BOM | UTF-8 BOM | UTF-8 BOM
No BOM | BOMなし | 无 BOM | BOM 없음
With BOM | BOMあり | 带 BOM | BOM 있음
Line endings | 改行コード | 换行符 | 줄바꿈
Invalid characters | 無効な文字 | 无效字符 | 잘못된 문자
Fail the file | ファイルを失敗扱いにする | 将该文件视为失败 | 파일을 실패로 처리
Replace (?) | 置換(?) | 替换为(?) | 대체(?)
Settings Presets | 設定プリセット | 设置预设 | 설정 프리셋
Output Format & Compression | 出力形式と圧縮 | 输出格式与压缩 | 출력 형식 및 압축
Audio Settings | 音声設定 | 音频设置 | 오디오 설정
Advanced Settings | 詳細設定 | 高级设置 | 고급 설정
Image Settings | 画像設定 | 图片设置 | 이미지 설정
Rotation & Background | 回転と背景 | 旋转与背景 | 회전 및 배경
Video Settings | 動画設定 | 视频设置 | 동영상 설정
Text Settings | テキスト設定 | 文本设置 | 텍스트 설정
Output & Result | 出力と結果 | 输出与结果 | 출력 및 결과
Choose a preset | プリセットを選択 | 选择预设 | 프리셋 선택
Apply | 適用 | 应用 | 적용
Save these settings as a preset | この設定をプリセットとして保存 | 将这些设置保存为预设 | 이 설정을 프리셋으로 저장
Delete preset | プリセットを削除 | 删除预设 | 프리셋 삭제
Preset name | プリセット名 | 预设名称 | 프리셋 이름
Last used settings | 前回使用した設定 | 上次使用的设置 | 마지막으로 사용한 설정
A preset stores all settings of this converter (except the source files and folders). | プリセットには、このコンバーターのすべての設定(ソースファイルとフォルダを除く)が保存されます。 | 预设会保存此转换器的所有设置(源文件和文件夹除外)。 | 프리셋에는 이 변환기의 모든 설정이 저장돼요(원본 파일과 폴더 제외).
Light BGM (M4A 96 kbps) | 軽量BGM(M4A 96 kbps) | 轻量 BGM(M4A 96 kbps) | 가벼운 BGM(M4A 96 kbps)
Small SE (OGG 64 kbps, mono) | 小型SE(OGG 64 kbps、モノラル) | 小体积音效(OGG 64 kbps,单声道) | 작은 효과음(OGG 64 kbps, 모노)
Lean PNG assets (80% quality) | 軽量PNGアセット(品質80%) | 精简 PNG 资源(质量 80%) | 슬림 PNG 에셋(품질 80%)
Light JPG (70% quality) | 軽量JPG(品質70%) | 轻量 JPG(质量 70%) | 가벼운 JPG(품질 70%)
Light 720p video | 軽量720p動画 | 轻量 720p 视频 | 가벼운 720p 동영상
Shift-JIS to UTF-8 | Shift-JISからUTF-8へ | Shift-JIS 转 UTF-8 | Shift-JIS에서 UTF-8로
Tick the extensions to process. | 処理する拡張子にチェックを入れてください。 | 勾选要处理的扩展名。 | 처리할 확장자를 선택하세요.
Create a sample and compare with the source | サンプルを作成して元ファイルと比較 | 创建样本并与源文件对比 | 샘플을 만들어 원본과 비교
Converts one file (the first in the folder) with the current settings and shows a before/after comparison (audio is playable). Nothing is written to your folders; processing all files still starts from the Start Conversion button. | 現在の設定でフォルダ内の最初の1ファイルを変換し、変換前後の比較を表示します(音声は再生できます)。フォルダには何も書き込まれません。すべてのファイルの処理は「変換を開始」ボタンから行います。 | 使用当前设置转换一个文件(文件夹中的第一个),并显示转换前后的对比(音频可播放)。不会向你的文件夹写入任何内容;处理全部文件仍需点击“开始转换”按钮。 | 현재 설정으로 폴더의 첫 번째 파일 하나를 변환하고 변환 전후를 비교해서 보여줘요(오디오는 재생할 수 있어요). 폴더에는 아무것도 저장되지 않으며, 모든 파일 처리는 '변환 시작' 버튼으로 시작해요.
Creating sample… | サンプルを作成中… | 正在创建样本… | 샘플 만드는 중…
Creating a sample, please wait | サンプルを作成中です。お待ちください | 正在创建样本,请稍候 | 샘플을 만드는 중이에요. 잠시만 기다려 주세요
Continue with all files | すべてのファイルで続行 | 继续处理全部文件 | 모든 파일로 계속
Play | 再生 | 播放 | 재생
Replace original files (back up to _backup) | 元のファイルを置き換える(_backupにバックアップ) | 替换原文件(备份到 _backup) | 원본 파일 대체(_backup에 백업)
Folder mode only. Results are written into the source folder. If the result has the same name, the original is backed up first to a _backup folder inside the source folder; if the extension changes, the original is kept and the result is added next to it. | フォルダモード専用です。結果はソースフォルダに書き込まれます。同じ名前の場合は、先に元のファイルをソースフォルダ内の_backupフォルダにバックアップします。拡張子が変わる場合は、元のファイルを残したまま、隣に結果を追加します。 | 仅限文件夹模式。结果会写入源文件夹。如果结果与原文件同名,会先将原文件备份到源文件夹内的 _backup 文件夹;如果扩展名改变,则保留原文件,并在其旁边添加结果文件。 | 폴더 모드 전용이에요. 결과는 원본 폴더에 저장돼요. 결과 파일 이름이 같으면 원본을 먼저 원본 폴더 안의 _backup 폴더에 백업하고, 확장자가 바뀌면 원본은 그대로 두고 그 옆에 결과 파일을 추가해요.
Undo | 元に戻す | 撤销 | 실행 취소
Undone | 元に戻しました | 已撤销 | 취소했어요
Undo failed | 元に戻せませんでした | 撤销失败 | 실행 취소 실패
Show more | もっと見る | 显示更多 | 더 보기
Undo = delete the result file, or restore the original from _backup if the result replaced it. | 元に戻す = 結果ファイルを削除します。結果が元のファイルを置き換えていた場合は_backupから元のファイルを復元します。 | 撤销 = 删除结果文件;如果结果替换了原文件,则从 _backup 恢复原文件。 | 실행 취소 = 결과 파일을 삭제해요. 결과가 원본을 대체했다면 _backup에서 원본을 복원해요.
Conversion finished | 変換が完了しました | 转换完成 | 변환 완료
Conversion failed | 変換に失敗しました | 转换失败 | 변환 실패
Volume normalization | 音量の正規化 | 音量标准化 | 볼륨 노멀라이즈
Off | オフ | 关 | 끔
Light | 弱 | 轻 | 약
Medium | 中 | 中 | 중
Loud | 強 | 响 | 강
Evens out loudness across files (RMS): Light -20 dB, Medium -16 dB, Loud -12 dB. Peaks are limited to -1 dB to avoid clipping. Needs an extra scan pass, so it takes a bit longer. | ファイル間の音量を均一にします(RMS): 弱 -20 dB、中 -16 dB、強 -12 dB。クリッピングを防ぐためピークは -1 dB に制限されます。追加のスキャンが必要なため、少し時間がかかります。 | 使各文件的响度保持一致(RMS):轻 -20 dB,中 -16 dB,响 -12 dB。为避免削波,峰值限制在 -1 dB。需要额外扫描一遍,因此耗时会稍长。 | 파일 간 음량을 고르게 맞춰요(RMS): 약 -20 dB, 중 -16 dB, 강 -12 dB. 클리핑을 막기 위해 피크는 -1 dB로 제한돼요. 추가 스캔이 필요해서 시간이 조금 더 걸려요.
Trim silence at start and end | 先頭と末尾の無音をカット | 裁剪开头和结尾的静音 | 시작과 끝의 무음 자르기
Keep OGG loop tags (LOOPSTART/LOOPLENGTH) | OGGのループタグを維持(LOOPSTART/LOOPLENGTH) | 保留 OGG 循环标签(LOOPSTART/LOOPLENGTH) | OGG 루프 태그 유지(LOOPSTART/LOOPLENGTH)
Loop tags are read from the source OGG, adjusted for sample rate/trimming, and written to the result OGG. The tags are written to both OGG (Vorbis) and OGG (Opus). The built-in RPGM MV/MZ loop reader understands OGG Vorbis tags, so choose OGG (Vorbis) for looping BGM. | ループタグは元のOGGから読み取り、サンプリングレートやトリミングに合わせて調整し、変換後のOGGに書き込みます。タグはOGG(Vorbis)とOGG(Opus)の両方に書き込まれます。RPGツクール MV/MZ内蔵のループ読み込みはOGG Vorbisのタグに対応しているため、ループするBGMにはOGG(Vorbis)を選んでください。 | 循环标签会从源 OGG 读取,根据采样率/裁剪进行调整,并写入结果 OGG。标签会同时写入 OGG (Vorbis) 和 OGG (Opus)。RPG Maker MV/MZ 内置的循环读取器只能识别 OGG Vorbis 标签,因此循环播放的 BGM 请选择 OGG (Vorbis)。 | 루프 태그는 원본 OGG에서 읽어 샘플레이트/자르기에 맞게 조정한 뒤 결과 OGG에 저장해요. 태그는 OGG(Vorbis)와 OGG(Opus) 모두에 저장돼요. RPG Maker MV/MZ의 내장 루프 리더는 OGG Vorbis 태그만 인식하므로, 반복 재생하는 BGM은 OGG(Vorbis)를 선택하세요.
Round to a multiple of | 次の倍数に丸める | 取整为以下数值的倍数 | 다음 배수로 맞추기
For tilesets/spritesheets so sizes stay grid-aligned (e.g. 48). Applies to Percent and Size resolution; never exceeds the source size. | タイルセットやスプライトシートのサイズをグリッドに揃えるための設定です(例: 48)。パーセントとサイズの解像度に適用され、元のサイズを超えることはありません。 | 用于图块集/精灵图,使尺寸与网格对齐(例如 48)。适用于百分比和大小两种分辨率方式;不会超过源尺寸。 | 타일셋/스프라이트시트의 크기를 그리드에 맞추기 위한 설정이에요(예: 48). 퍼센트와 크기 해상도에 적용되며 원본 크기를 넘지 않아요.
Dithering when PNG colors are reduced | PNGの減色時にディザリング | 减少 PNG 颜色时使用抖动 | PNG 색상 줄일 때 디더링
Output Folder | 出力フォルダ | 输出文件夹 | 출력 폴더
Overwrite Originals | 元ファイルを上書き | 覆盖原文件 | 원본 덮어쓰기
Back up to the _backup folder | _backupフォルダにバックアップ | 备份到 _backup 文件夹 | _backup 폴더에 백업
Results are written straight into the source folder. If a result has the same name as the original, the original is overwritten; when ticked, the original is first copied to a _backup folder inside the source folder (clashing names get (1)). If the extension changes, the original is kept and the result is added next to it. | 結果はソースフォルダに直接書き込まれます。結果が元のファイルと同じ名前の場合は元のファイルが上書きされます。チェックを入れると、先に元のファイルをソースフォルダ内の_backupフォルダにコピーします(名前が重複する場合は(1)が付きます)。拡張子が変わる場合は、元のファイルを残したまま、隣に結果を追加します。 | 结果会直接写入源文件夹。如果结果与原文件同名,则原文件会被覆盖;勾选后,会先将原文件复制到源文件夹内的 _backup 文件夹(重名时会加上 (1))。如果扩展名改变,则保留原文件,并在其旁边添加结果文件。 | 결과는 원본 폴더에 바로 저장돼요. 결과 파일 이름이 원본과 같으면 원본이 덮어써져요. 체크하면 원본을 먼저 원본 폴더 안의 _backup 폴더에 복사해요(이름이 겹치면 (1)이 붙어요). 확장자가 바뀌면 원본은 그대로 두고 그 옆에 결과 파일을 추가해요.
Warning: without a backup the originals are overwritten permanently and the result cannot be undone. Make sure you have another copy. | 警告: バックアップなしでは元のファイルが完全に上書きされ、元に戻せません。必ず別のコピーを保管してください。 | 警告:不备份的话,原文件会被永久覆盖,且无法撤销。请确保你有另一份副本。 | 경고: 백업하지 않으면 원본이 영구적으로 덮어써지며 되돌릴 수 없어요. 다른 사본이 있는지 꼭 확인하세요.
Create comparison sample | 比較サンプルを作成 | 创建对比样本 | 비교 샘플 만들기
No backup | バックアップなし | 不备份 | 백업 안 함
Silence at the start and end (below about -50 dBFS) is removed, leaving a 10 ms margin. The middle of the file is untouched. Handy for SE/BGM with blank gaps; the result gets shorter and loop tags are adjusted automatically. | 先頭と末尾の無音(約 -50 dBFS 未満)を、10 ms の余白を残して削除します。ファイルの中間部分は変更されません。無音の隙間があるSEやBGMに便利です。結果は短くなり、ループタグは自動で調整されます。 | 会移除开头和结尾的静音(低于约 -50 dBFS),并保留 10 ms 的余量。文件中间部分不受影响。适合处理首尾带空白的音效/BGM;结果会变短,循环标签会自动调整。 | 시작과 끝의 무음(약 -50 dBFS 미만)을 10 ms 여유를 남기고 제거해요. 파일 중간 부분은 그대로예요. 앞뒤에 빈 구간이 있는 효과음/BGM에 편리해요. 결과가 짧아지고 루프 태그는 자동으로 조정돼요.
When PNG colors are reduced (Quality below 100%), color error is spread to neighboring pixels so gradients (skin, sky, shadows) look smooth without color bands, but slightly noisy and the file can be several times larger than without dithering. Good for gradient images; leave it off for pixel art. | PNGの色数を減らす場合(品質が100%未満)、色の誤差を周囲のピクセルに拡散させることで、グラデーション(肌、空、影など)を色の段差なく滑らかに見せます。ただし少しノイズが乗り、ディザリングなしの場合の数倍のファイルサイズになることがあります。グラデーションのある画像に向いており、ピクセルアートではオフにしてください。 | 减少 PNG 颜色数时(质量低于 100%),会将色彩误差扩散到相邻像素,使渐变(肤色、天空、阴影)平滑、没有色带,但会略有噪点,文件可能比不使用抖动时大数倍。适合带渐变的图片;像素画请保持关闭。 | PNG 색상 수를 줄일 때(품질 100% 미만) 색상 오차를 주변 픽셀로 퍼뜨려 그라데이션(피부, 하늘, 그림자)이 색 띠 없이 부드럽게 보이지만, 약간 노이즈가 생기고 디더링을 쓰지 않을 때보다 파일이 몇 배 커질 수 있어요. 그라데이션이 있는 이미지에 적합하며, 픽셀 아트에는 꺼 두세요.
Special Asset Converter | 特殊アセットコンバーター | 特殊资源转换器 | 특수 에셋 변환기
Convert game-engine assets: Circus audio (.pcm) to OGG/WAV and Circus images (.crx) to PNG | ゲームエンジンのアセットを変換します: Circusの音声(.pcm)をOGG/WAVに、Circusの画像(.crx)をPNGに | 转换游戏引擎资源:将 Circus 音频(.pcm)转为 OGG/WAV,将 Circus 图片(.crx)转为 PNG | 게임 엔진 에셋을 변환해요: Circus 오디오(.pcm)를 OGG/WAV로, Circus 이미지(.crx)를 PNG로
Circus (Adv32) assets | Circus(Adv32)アセット | Circus(Adv32)资源 | Circus(Adv32) 에셋
Result of .pcm audio | .pcm音声の変換結果 | .pcm 音频的结果 | .pcm 오디오 결과
Always WAV | 常にWAV | 始终为 WAV | 항상 WAV
Check Compatibility | 互換性を確認 | 检查兼容性 | 호환성 확인
Compatibility Checker | 互換性チェッカー | 兼容性检查器 | 호환성 검사기
Target engine | 対象エンジン | 目标引擎 | 대상 엔진
Checking result files… | 結果ファイルを確認中… | 正在检查结果文件… | 결과 파일 확인 중…
No problems detected for this engine. | このエンジンでは問題は検出されませんでした。 | 未检测到此引擎存在问题。 | 이 엔진에서는 문제가 발견되지 않았어요.
Info | 情報 | 信息 | 정보
Warning | 警告 | 警告 | 경고
Incompatible | 非互換 | 不兼容 | 호환되지 않음
Repack this folder | このフォルダを再パック | 重新打包此文件夹 | 이 폴더 다시 묶기
RPGM MV/MZ: OGG 96 kbps | RPGツクール MV/MZ: OGG 96 kbps | RPGM MV/MZ:OGG 96 kbps | RPGM MV/MZ: OGG 96 kbps
RPGM MV/MZ: M4A 96 kbps (OGG counterpart) | RPGツクール MV/MZ: M4A 96 kbps(OGGの対応ファイル) | RPGM MV/MZ:M4A 96 kbps(对应 OGG 的配套文件) | RPGM MV/MZ: M4A 96 kbps(OGG 짝 파일)
Ren'Py: OGG 128 kbps | Ren'Py: OGG 128 kbps | Ren'Py:OGG 128 kbps | Ren'Py: OGG 128 kbps
Kirikiri: WAV 44100 Hz (safest) | 吉里吉里: WAV 44100 Hz(最も安全) | Kirikiri:WAV 44100 Hz(最稳妥) | Kirikiri: WAV 44100 Hz(가장 안전)
RPGM tileset: PNG 50%, multiple of 48 | RPGツクール タイルセット: PNG 50%、48の倍数 | RPGM 图块集:PNG 50%,48 的倍数 | RPGM 타일셋: PNG 50%, 48의 배수
Ren'Py: WEBP 85% (lean) | Ren'Py: WEBP 85%(軽量) | Ren'Py:WEBP 85%(精简) | Ren'Py: WEBP 85%(슬림)
Kirikiri: full-quality PNG | 吉里吉里: 高品質PNG | Kirikiri:原画质 PNG | Kirikiri: 최고 품질 PNG
RPGM MV/MZ: WebM 720p | RPGツクール MV/MZ: WebM 720p | RPGM MV/MZ:WebM 720p | RPGM MV/MZ: WebM 720p
RPGM mobile/iOS: MP4 H.264 720p | RPGツクール モバイル/iOS: MP4 H.264 720p | RPGM 移动端/iOS:MP4 H.264 720p | RPGM 모바일/iOS: MP4 H.264 720p
Plugin Manager | プラグインマネージャー | 插件管理器 | 플러그인 관리자
Scan RPG Maker MV/MZ plugins and manage plugins.js | RPG Maker MV/MZのプラグインをスキャンし、plugins.jsを管理します | 扫描 RPG Maker MV/MZ 插件并管理 plugins.js | RPG Maker MV/MZ 플러그인을 스캔하고 plugins.js를 관리합니다
Plugin Scanner | プラグインスキャナー | 插件扫描器 | 플러그인 스캐너
Find editable texts and values in plugin files | プラグインファイル内の編集可能なテキストと値を検索します | 查找插件文件中可编辑的文本和数值 | 플러그인 파일에서 편집 가능한 텍스트와 값을 찾습니다
Plugin.js Editor | Plugin.jsエディター | Plugin.js 编辑器 | Plugin.js 편집기
Enable/disable plugins and add new ones | プラグインの有効化/無効化と新規追加を行います | 启用/禁用插件并添加新插件 | 플러그인을 활성화/비활성화하고 새로 추가합니다
Plugin folder (js/plugins) | プラグインフォルダー (js/plugins) | 插件文件夹 (js/plugins) | 플러그인 폴더 (js/plugins)
Scan | スキャン | 扫描 | 스캔
No plugin (.js) files in this folder. | このフォルダーにプラグイン (.js) ファイルがありません。 | 此文件夹中没有插件 (.js) 文件。 | 이 폴더에 플러그인 (.js) 파일이 없어요.
No non-ASCII texts or editable default values were found. | 非ASCIIのテキストや編集可能な既定値は見つかりませんでした。 | 未找到非 ASCII 文本或可编辑的默认值。 | 비ASCII 텍스트나 편집 가능한 기본값을 찾지 못했어요.
Plugin information | プラグイン情報 | 插件信息 | 플러그인 정보
Plugin Editing Area | プラグイン編集エリア | 插件编辑区 | 플러그인 편집 영역
All | すべて | 全部 | 전체
Texts | テキスト | 文本 | 텍스트
Values | 値 | 数值 | 값
Search… | 検索… | 搜索… | 검색…
Text in code | コード内のテキスト | 代码中的文本 | 코드 내 텍스트
Annotation text | 注釈テキスト | 注释文本 | 주석 텍스트
Default value in code | コード内の既定値 | 代码中的默认值 | 코드 내 기본값
Text parameter (plugins.js) | テキストパラメーター (plugins.js) | 文本参数 (plugins.js) | 텍스트 매개변수 (plugins.js)
Value parameter (plugins.js) | 値パラメーター (plugins.js) | 数值参数 (plugins.js) | 값 매개변수 (plugins.js)
@default value | @default値 | @default 值 | @default 값
Translation | 翻訳 | 翻译 | 번역
New value | 新しい値 | 新值 | 새 값
Current value | 現在の値 | 当前值 | 현재 값
Output folder | 出力フォルダー | 输出文件夹 | 출력 폴더
Apply | 適用 | 应用 | 적용
Pick an output folder first. | 先に出力フォルダーを選択してください。 | 请先选择输出文件夹。 | 먼저 출력 폴더를 선택해 주세요.
No changes to apply yet. | 適用する変更はまだありません。 | 暂无可应用的更改。 | 아직 적용할 변경 사항이 없어요.
Only changed plugin files are written to the output folder (same file names). | 変更されたプラグインファイルのみが出力フォルダーに書き込まれます (ファイル名は同じ)。 | 仅将已更改的插件文件写入输出文件夹 (文件名相同)。 | 변경된 플러그인 파일만 출력 폴더에 기록돼요 (파일 이름은 동일).
Upload plugins.js | plugins.jsをアップロード | 上传 plugins.js | plugins.js 업로드
Upload New Plugin (.js) | 新しいプラグイン (.js) をアップロード | 上传新插件 (.js) | 새 플러그인 (.js) 업로드
Add Plugin | プラグインを追加 | 添加插件 | 플러그인 추가
Save Plugin.js | Plugin.jsを保存 | 保存 Plugin.js | Plugin.js 저장
Plugin List | プラグイン一覧 | 插件列表 | 플러그인 목록
Search plugin | プラグインを検索 | 搜索插件 | 플러그인 검색
Enabled | 有効 | 已启用 | 활성화됨
Disabled | 無効 | 已禁用 | 비활성화됨
NEW | 新規 | 新增 | 신규
No matching plugins. | 一致するプラグインがありません。 | 没有匹配的插件。 | 일치하는 플러그인이 없어요.
Tap a plugin to see its information and change its status. | プラグインをタップすると、情報の表示と状態の変更ができます。 | 点按插件可查看其信息并更改状态。 | 플러그인을 탭하면 정보를 보고 상태를 변경할 수 있어요.
Name | 名前 | 名称 | 이름
Status | 状態 | 状态 | 상태
Description | 説明 | 说明 | 설명
Parameters | パラメーター | 参数 | 매개변수
(none) | (なし) | (无) | (없음)
Load order | 読み込み順 | 加载顺序 | 로드 순서
Upload plugins.js first. | 先にplugins.jsをアップロードしてください。 | 请先上传 plugins.js。 | 먼저 plugins.js를 업로드해 주세요.
Unsaved changes will be lost. | 保存していない変更は失われます。 | 未保存的更改将会丢失。 | 저장하지 않은 변경 사항은 사라져요.
Leave | 離れる | 离开 | 나가기
Stay | 留まる | 留下 | 머물기
There are unsaved changes. | 保存されていない変更があります。 | 有未保存的更改。 | 저장되지 않은 변경 사항이 있어요.
Plugin Checker | プラグインチェッカー | 插件检查器 | 플러그인 검사기
Check plugins.js vs the plugin folder: missing, duplicate, dependencies, order | plugins.jsとプラグインフォルダーを照合: 欠落、重複、依存関係、順序 | 对比 plugins.js 与插件文件夹: 缺失、重复、依赖关系、顺序 | plugins.js와 플러그인 폴더 비교: 누락, 중복, 종속성, 순서
plugins.js Comparer | plugins.js比較 | plugins.js 对比器 | plugins.js 비교기
Compare two plugins.js: added, removed, status, parameters, order | 2つのplugins.jsを比較: 追加、削除、状態、パラメーター、順序 | 比较两个 plugins.js: 新增、删除、状态、参数、顺序 | plugins.js 두 개를 비교: 추가, 삭제, 상태, 매개변수, 순서
View all information | すべての情報を表示 | 查看全部信息 | 모든 정보 보기
plugins.js (optional, for plugin parameters) | plugins.js (任意、プラグインパラメーター用) | plugins.js (可选，用于插件参数) | plugins.js (선택 사항, 플러그인 매개변수용)
If picked (or found in the game/js folder), text and value parameters in plugins.js are scanned and editable too. Parameters holding nested JSON are skipped. | 選択した場合 (またはgame/jsフォルダーで見つかった場合)、plugins.js内のテキストと値のパラメーターもスキャンされ、編集できます。ネストされたJSONを含むパラメーターはスキップされます。 | 如果已选择 (或在 game/js 文件夹中找到)，也会扫描并可编辑 plugins.js 中的文本和数值参数。包含嵌套 JSON 的参数将被跳过。 | 선택하면 (또는 game/js 폴더에서 발견되면) plugins.js의 텍스트 및 값 매개변수도 스캔되어 편집할 수 있어요. 중첩된 JSON이 들어 있는 매개변수는 건너뜁니다.
Export / import plugin translation | プラグイン翻訳のエクスポート/インポート | 导出/导入插件翻译 | 플러그인 번역 내보내기/가져오기
Export plugin texts | プラグインテキストをエクスポート | 导出插件文本 | 플러그인 텍스트 내보내기
Import translation | 翻訳をインポート | 导入翻译 | 번역 가져오기
No translation matched the scanned texts. | スキャンしたテキストに一致する翻訳がありませんでした。 | 没有与已扫描文本匹配的翻译。 | 스캔한 텍스트와 일치하는 번역이 없어요.
There are no texts to export. | エクスポートするテキストがありません。 | 没有可导出的文本。 | 내보낼 텍스트가 없어요.
If a file already exists in the output folder, a .bak copy is kept before it is overwritten. | 出力フォルダーに同名のファイルがある場合、上書き前に.bakのコピーが保存されます。 | 如果输出文件夹中已存在同名文件，覆盖前会保留一份 .bak 副本。 | 출력 폴더에 같은 파일이 이미 있으면 덮어쓰기 전에 .bak 사본을 보관해요.
Plugin folder (optional, for warnings) | プラグインフォルダー (任意、警告用) | 插件文件夹 (可选，用于警告) | 플러그인 폴더 (선택 사항, 경고용)
Up | 上へ | 上移 | 위로
Down | 下へ | 下移 | 아래로
Remove | 削除 | 移除 | 제거
Remove from list? | リストから削除しますか? | 从列表中移除? | 목록에서 제거할까요?
Save profile | プロファイルを保存 | 保存配置方案 | 프로필 저장
Apply profile | プロファイルを適用 | 应用配置方案 | 프로필 적용
Profile name | プロファイル名 | 方案名称 | 프로필 이름
No saved profiles yet. | 保存されたプロファイルはまだありません。 | 暂无已保存的配置方案。 | 저장된 프로필이 아직 없어요.
A profile stores each plugin's enabled/disabled state; applying it only changes plugins with the same name. | プロファイルは各プラグインの有効/無効の状態を保存します。適用すると、同じ名前のプラグインのみが変更されます。 | 配置方案会保存每个插件的启用/禁用状态；应用时只会更改名称相同的插件。 | 프로필은 각 플러그인의 활성화/비활성화 상태를 저장해요. 적용하면 이름이 같은 플러그인만 변경됩니다.
Plugin Warnings | プラグインの警告 | 插件警告 | 플러그인 경고
View Parameters | パラメーターを表示 | 查看参数 | 매개변수 보기
Plugin Parameters | プラグインパラメーター | 插件参数 | 플러그인 매개변수
Search parameter | パラメーターを検索 | 搜索参数 | 매개변수 검색
Done | 完了 | 完成 | 완료
Warnings | 警告 | 警告 | 경고
No problems found. | 問題は見つかりませんでした。 | 未发现问题。 | 문제를 찾지 못했어요.
Warnings for this plugin | このプラグインの警告 | 此插件的警告 | 이 플러그인의 경고
ERROR | エラー | 错误 | 오류
WARNING | 警告 | 警告 | 경고
INFO | 情報 | 信息 | 정보
plugins.js | plugins.js | plugins.js | plugins.js
Check | チェック | 检查 | 검사
Pick plugins.js and the plugin folder. Checked: duplicate names, registered plugins whose file is missing, unregistered files, empty files, and dependencies (@base, @orderAfter, @orderBefore) with their order. | plugins.jsとプラグインフォルダーを選択してください。チェック内容: 名前の重複、ファイルが欠落している登録済みプラグイン、未登録ファイル、空ファイル、依存関係 (@base、@orderAfter、@orderBefore) とその順序。 | 请选择 plugins.js 和插件文件夹。检查内容: 重名、已登记但文件缺失的插件、未登记的文件、空文件，以及依赖关系 (@base、@orderAfter、@orderBefore) 及其顺序。 | plugins.js와 플러그인 폴더를 선택해 주세요. 검사 항목: 이름 중복, 파일이 없는 등록된 플러그인, 등록되지 않은 파일, 빈 파일, 종속성 (@base, @orderAfter, @orderBefore)과 그 순서.
Pick plugins.js first. | 先にplugins.jsを選択してください。 | 请先选择 plugins.js。 | 먼저 plugins.js를 선택해 주세요.
plugins.js A (old) | plugins.js A (旧) | plugins.js A (旧) | plugins.js A (이전)
plugins.js B (new) | plugins.js B (新) | plugins.js B (新) | plugins.js B (최신)
Pick two plugins.js files; the result appears automatically. | plugins.jsを2つ選択すると、結果が自動的に表示されます。 | 选择两个 plugins.js 后，结果会自动显示。 | plugins.js 두 개를 선택하면 결과가 자동으로 표시돼요.
Both plugins.js are equivalent (no differences). | 2つのplugins.jsは同等です (差異なし)。 | 两个 plugins.js 等效 (无差异)。 | 두 plugins.js는 동일해요 (차이 없음).
Added | 追加 | 新增 | 추가됨
Removed | 削除 | 已删除 | 삭제됨
Params | パラメーター | 参数 | 매개변수
Order | 順序 | 顺序 | 순서
ADDED | 追加 | 新增 | 추가됨
REMOVED | 削除 | 已删除 | 삭제됨
STATUS | 状態 | 状态 | 상태
PARAMETERS | パラメーター | 参数 | 매개변수
ORDER | 順序 | 顺序 | 순서
plugins.js (position, status, name): | plugins.js (位置、状態、名前): | plugins.js (位置、状态、名称): | plugins.js (위치, 상태, 이름):
Parameter differences: | パラメーターの差異: | 参数差异: | 매개변수 차이:
Plugin header: | プラグインヘッダー: | 插件头部: | 플러그인 헤더:
May be intentional | 問題ない可能性あり | 可能是有意为之 | 의도된 것일 수 있음
Almost certainly a problem | ほぼ確実に問題あり | 几乎可以肯定有问题 | 거의 확실히 문제임
Tap to see the code | タップしてコードを表示 | 点按查看代码 | 탭하여 코드 보기
Ignore… | 無視… | 忽略… | 무시…
Ignore finding | 検出項目を無視 | 忽略此项 | 검출 항목 무시
Ignored findings no longer show in later scans (applies to all games). Restore them with the Ignored button. | 無視した項目は以降のスキャンに表示されません (すべてのゲームに適用)。「無視済み」ボタンで元に戻せます。 | 被忽略的项目不会再出现在之后的扫描中 (适用于所有游戏)。可通过“已忽略”按钮恢复。 | 무시한 항목은 이후 스캔에 표시되지 않아요 (모든 게임에 적용). '무시됨' 버튼으로 복원할 수 있어요.
Ignore for this plugin | このプラグインで無視 | 对此插件忽略 | 이 플러그인에서 무시
Ignore this type for all plugins | この種類をすべてのプラグインで無視 | 对所有插件忽略此类型 | 이 유형을 모든 플러그인에서 무시
Ignored findings | 無視した検出項目 | 已忽略的项目 | 무시한 검출 항목
Restore all | すべて復元 | 全部恢复 | 모두 복원
Restore | 復元 | 恢复 | 복원
all plugins | すべてのプラグイン | 所有插件 | 모든 플러그인
Search plugin name or text | プラグイン名またはテキストを検索 | 搜索插件名称或文本 | 플러그인 이름 또는 텍스트 검색
Duplicate name | 名前の重複 | 名称重复 | 이름 중복
Missing file (enabled) | ファイル欠落 (有効) | 文件缺失 (已启用) | 파일 없음 (활성화)
Missing file (disabled) | ファイル欠落 (無効) | 文件缺失 (已禁用) | 파일 없음 (비활성화)
Empty file | 空ファイル | 空文件 | 빈 파일
Unregistered | 未登録 | 未登记 | 미등록
@base missing | @baseがありません | 缺少 @base | @base 없음
@base disabled | @baseが無効 | @base 已禁用 | @base 비활성화됨
@base order | @baseの順序 | @base 顺序 | @base 순서
@orderAfter order | @orderAfterの順序 | @orderAfter 顺序 | @orderAfter 순서
@orderBefore order | @orderBeforeの順序 | @orderBefore 顺序 | @orderBefore 순서
Enabled but its .js file is missing from the plugin folder (the game may crash). | 有効ですが、.jsファイルがプラグインフォルダーにありません (ゲームがクラッシュする可能性があります)。 | 已启用，但其 .js 文件不在插件文件夹中 (游戏可能崩溃)。 | 활성화되어 있지만 .js 파일이 플러그인 폴더에 없어요 (게임이 중단될 수 있어요).
Disabled and its .js file is not in the plugin folder yet (maybe an unfinished plugin). | 無効で、.jsファイルもまだプラグインフォルダーにありません (未完成のプラグインかもしれません)。 | 已禁用，且其 .js 文件尚未放入插件文件夹 (可能是未完成的插件)。 | 비활성화되어 있고 .js 파일도 아직 플러그인 폴더에 없어요 (미완성 플러그인일 수 있어요).
The plugin file is empty (0 bytes). | プラグインファイルが空です (0バイト)。 | 插件文件为空 (0 字节)。 | 플러그인 파일이 비어 있어요 (0바이트).
The file is in the plugin folder but not registered in plugins.js. | ファイルはプラグインフォルダーにありますが、plugins.jsに登録されていません。 | 文件在插件文件夹中，但未在 plugins.js 中登记。 | 파일이 플러그인 폴더에 있지만 plugins.js에 등록되어 있지 않아요.
Copy this page | このページをコピー | 复制此页面 | 이 페이지 복사
Copied | コピーしました | 已复制 | 복사됨
Loading audio… | 音声を読み込み中… | 正在加载音频… | 오디오 로드 중…
Audio cannot be played | 音声を再生できません | 无法播放音频 | 오디오를 재생할 수 없어요
Play | 再生 | 播放 | 재생
Pause | 一時停止 | 暂停 | 일시정지
Processing... | 処理中... | 处理中... | 처리 중...
Output file name | 出力ファイル名 | 输出文件名 | 출력 파일 이름
Translate text | テキストを翻訳 | 翻译文本 | 텍스트 번역
Check packing integrity | パッキングの整合性を確認 | 检查打包完整性 | 패킹 무결성 확인
Packing integrity | パッキングの整合性 | 打包完整性 | 패킹 무결성
Source files checked | 確認したソースファイル | 已检查的源文件 | 확인한 원본 파일
Size matches source | ソースとサイズが一致 | 大小与源文件一致 | 원본과 크기 일치
Size differs | サイズが異なる | 大小不一致 | 크기가 다름
Missing from archive / unreadable | アーカイブに存在しない / 読み取り不可 | 归档中缺失 / 无法读取 | 아카이브에 없음 / 읽을 수 없음
Content matches source (CRC32) | 内容がソースと一致 (CRC32) | 内容与源文件一致 (CRC32) | 내용이 원본과 일치 (CRC32)
The archive matches the source folder | アーカイブはソースフォルダーと一致しています | 归档与源文件夹一致 | 아카이브가 원본 폴더와 일치해요
The archive is read back and every file is extracted to memory and compared to the source folder. For formats that rebuild their contents (e.g. Scene.pck) the extracted files are compared, not the archive bytes. | アーカイブを読み戻し、すべてのファイルをメモリに展開してソースフォルダーと比較します。内容を再構築する形式 (例: Scene.pck) では、アーカイブのバイト列ではなく展開されたファイルを比較します。 | 读回归档，将所有文件解压到内存并与源文件夹比较。对于会重建内容的格式 (例如 Scene.pck)，比较的是解压后的文件，而非归档的字节。 | 아카이브를 다시 읽어 모든 파일을 메모리에 추출한 뒤 원본 폴더와 비교해요. 내용을 다시 구성하는 형식 (예: Scene.pck)은 아카이브 바이트가 아니라 추출된 파일을 비교합니다.
View contents as text | 内容をテキストで表示 | 以文本查看内容 | 내용을 텍스트로 보기
File contents as text | テキストとしてのファイル内容 | 文件内容 (文本) | 파일 내용 (텍스트)
(first 1 MB shown) | (先頭1 MBを表示) | (显示前 1 MB) | (처음 1 MB만 표시)
The file could not be read | ファイルを読み込めませんでした | 无法读取该文件 | 파일을 읽을 수 없어요
Online Translation | オンライン翻訳 | 在线翻译 | 온라인 번역
Translation Service | 翻訳サービス | 翻译服务 | 번역 서비스
Translation Languages | 翻訳言語 | 翻译语言 | 번역 언어
Translation Rows | 翻訳行数 | 翻译行数 | 번역 행 수
Use API Key | APIキーを使用 | 使用 API 密钥 | API 키 사용
Bilibili model | Bilibiliモデル | Bilibili 模型 | Bilibili 모델
Refill | 再入力 | 重新填充 | 다시 채우기
Lingva servers (one per line) | Lingvaサーバー(1行に1つ) | Lingva 服务器(每行一个) | Lingva 서버(한 줄에 하나)
Provider | プロバイダー | 提供商 | 제공업체
API Key | APIキー | API 密钥 | API 키
Provider URL | プロバイダーURL | 提供商 URL | 제공업체 URL
Base URL of an OpenAI-style API, e.g. https://host/v1 (without /chat/completions). | OpenAI形式APIのベースURL(例: https://host/v1、/chat/completionsは含めない)。 | OpenAI 风格 API 的基础 URL,例如 https://host/v1(不含 /chat/completions)。 | OpenAI 방식 API의 기본 URL입니다. 예: https://host/v1 (/chat/completions 제외)
Load model list | モデル一覧を読み込む | 加载模型列表 | 모델 목록 불러오기
Loading models… | モデルを読み込み中… | 正在加载模型… | 모델 불러오는 중…
Enter the API key, then press Load model list. | APIキーを入力してから「モデル一覧を読み込む」を押してください。 | 请输入 API 密钥,然后点击“加载模型列表”。 | API 키를 입력한 후 '모델 목록 불러오기'를 누르세요.
Model (manual, if no list is available) | モデル(一覧がない場合は手動入力) | 模型(无可用列表时手动输入) | 모델(목록이 없으면 직접 입력)
"""

    const val T2 = """
Auto-fill parts that are not translated with the Original Text | 翻訳されていない部分を原文で自動補完 | 用原文自动填充未翻译的部分 | 번역되지 않은 부분을 원문으로 자동 채우기
Automatic (Auto) | 自動(Auto) | 自动(Auto) | 자동(Auto)
Show | 表示 | 显示 | 표시
Hide | 非表示 | 隐藏 | 숨기기
Model | モデル | 模型 | 모델
Enter a model name your account can use. | アカウントで使用できるモデル名を入力してください。 | 请输入您的账号可使用的模型名称。 | 계정에서 사용할 수 있는 모델 이름을 입력하세요.
Google Cloud Translation API (v2). The glossary uses placeholders. | Google Cloud Translation API (v2)。用語集はプレースホルダーを使用します。 | Google Cloud Translation API (v2)。术语表使用占位符。 | Google Cloud Translation API (v2). 용어집은 플레이스홀더를 사용합니다.
OpenRouter: one key for many models (model names look like provider/model; some end with :free). The glossary is sent in the prompt. | OpenRouter: 1つのキーで多数のモデルを利用できます(モデル名は provider/model の形式で、末尾が :free のものもあります)。用語集はプロンプトで送信されます。 | OpenRouter:一个密钥即可使用多种模型(模型名称形如 provider/model,部分以 :free 结尾)。术语表通过提示词发送。 | OpenRouter: 키 하나로 여러 모델을 사용할 수 있습니다(모델 이름은 provider/model 형식이며 일부는 :free로 끝납니다). 용어집은 프롬프트로 전송됩니다.
DeepL API (suffix :fx = Free plan). The glossary uses placeholders. | DeepL API(接尾辞 :fx = 無料プラン)。用語集はプレースホルダーを使用します。 | DeepL API(后缀 :fx = 免费套餐)。术语表使用占位符。 | DeepL API(접미사 :fx = 무료 요금제). 용어집은 플레이스홀더를 사용합니다.
Language model (LLM): the glossary is sent in the prompt. | 言語モデル(LLM): 用語集はプロンプトで送信されます。 | 语言模型(LLM):术语表通过提示词发送。 | 언어 모델(LLM): 용어집은 프롬프트로 전송됩니다.
Source Language | 原文の言語 | 源语言 | 원문 언어
Target Language | 翻訳先の言語 | 目标语言 | 번역 대상 언어
Translate | 翻訳 | 翻译 | 번역
Empty fields | 空の欄 | 空白字段 | 빈 항목
This page | このページ | 当前页 | 이 페이지
All rows | すべての行 | 所有行 | 모든 행
All rows and This page overwrite existing entries (Undo can revert). | 「すべての行」と「このページ」は既存の内容を上書きします(元に戻すで復元できます)。 | “所有行”和“当前页”会覆盖现有内容(可通过撤销恢复)。 | '모든 행'과 '이 페이지'는 기존 내용을 덮어씁니다(실행 취소로 되돌릴 수 있습니다).
Online Translation Glossary | オンライン翻訳の用語集 | 在线翻译术语表 | 온라인 번역 용어집
Source text | 原文 | 原文 | 원문
Translation | 翻訳 | 译文 | 번역
Copy from editor glossary | エディターの用語集からコピー | 从编辑器术语表复制 | 편집기 용어집에서 복사
No terms yet. | 用語はまだありません。 | 暂无术语。 | 아직 용어가 없습니다.
Translation Quality (LLM) | 翻訳品質(LLM) | 翻译质量(LLM) | 번역 품질(LLM)
Language style | 文体 | 语言风格 | 문체
Natural | 自然 | 自然 | 자연스럽게
Casual | カジュアル | 口语 | 캐주얼
Formal | フォーマル | 正式 | 격식체
Literal (close to the source) | 直訳(原文に忠実) | 直译(贴近原文) | 직역(원문에 충실)
Context notes (optional) | 文脈メモ(任意) | 上下文说明(可选) | 문맥 메모(선택)
E.g. genre, mood, relationships, how names are addressed. Sent to the model with every request. | 例: ジャンル、雰囲気、人間関係、名前の呼び方。リクエストごとにモデルへ送信されます。 | 例如:题材、氛围、人物关系、称呼方式。每次请求都会发送给模型。 | 예: 장르, 분위기, 인물 관계, 이름 호칭. 모든 요청과 함께 모델로 전송됩니다.
Include the 3 previous rows as context | 前の3行を文脈として含める | 包含前 3 行作为上下文 | 이전 3행을 문맥으로 포함
Helps pronouns and conversation tone; uses more tokens. | 代名詞や会話のトーンの精度が上がりますが、トークンを多く消費します。 | 有助于处理代词和对话语气,但会消耗更多 token。 | 대명사와 대화 어조를 파악하는 데 도움이 되지만 토큰을 더 많이 사용합니다.
This section only applies to LLM providers (Gemini, OpenAI, DeepSeek, Claude, Groq, Custom). | この設定はLLMプロバイダー(Gemini、OpenAI、DeepSeek、Claude、Groq、カスタム)にのみ適用されます。 | 本部分仅适用于 LLM 提供商(Gemini、OpenAI、DeepSeek、Claude、Groq、自定义)。 | 이 항목은 LLM 제공업체(Gemini, OpenAI, DeepSeek, Claude, Groq, 사용자 지정)에만 적용됩니다.
Test connection | 接続テスト | 测试连接 | 연결 테스트
Testing… | テスト中… | 正在测试… | 테스트 중…
Parallel requests | 並列リクエスト | 并行请求 | 병렬 요청
Faster, but more likely to hit rate limits (HTTP 429). Not used for Lingva. | 高速になりますが、レート制限(HTTP 429)に達しやすくなります。Lingvaでは使用されません。 | 速度更快,但更容易触发速率限制(HTTP 429)。Lingva 不使用此项。 | 더 빠르지만 요청 제한(HTTP 429)에 걸릴 가능성이 높아집니다. Lingva에서는 사용되지 않습니다.
Translation Results | 翻訳結果 | 翻译结果 | 번역 결과
Use cache (skip text already translated with the same settings) | キャッシュを使用(同じ設定で翻訳済みのテキストをスキップ) | 使用缓存(跳过已用相同设置翻译过的文本) | 캐시 사용(같은 설정으로 이미 번역한 텍스트는 건너뜀)
Auto-wrap lines when the original has several lines | 原文が複数行の場合は自動で折り返す | 原文为多行时自动换行 | 원문이 여러 줄이면 자동 줄바꿈
Max line width (characters) | 最大行幅(文字数) | 最大行宽(字符数) | 최대 줄 너비(글자 수)
Generate from text | テキストから生成 | 从文本生成 | 텍스트에서 생성
Finding terms… | 用語を検索中… | 正在查找术语… | 용어 찾는 중…
No repeated terms were found. | 繰り返し出てくる用語は見つかりませんでした。 | 未找到重复出现的术语。 | 반복되는 용어를 찾지 못했습니다.
Finds repeated names/terms (capitalised Latin names, katakana, names with honorifics) and translates them with the selected provider. | 繰り返し出てくる名前や用語(大文字始まりのラテン文字の名前、カタカナ、敬称付きの名前)を検出し、選択したプロバイダーで翻訳します。 | 查找重复出现的名称/术语(首字母大写的拉丁字母名称、片假名、带敬称的名称),并使用所选提供商进行翻译。 | 반복되는 이름/용어(대문자로 시작하는 라틴 문자 이름, 가타카나, 경칭이 붙은 이름)를 찾아 선택한 제공업체로 번역합니다.
Online | オンライン | 在线 | 온라인
Cancelled; partial results were applied. | キャンセルしました。途中までの結果は適用されました。 | 已取消,已应用部分结果。 | 취소되었습니다. 일부 결과는 적용되었습니다.
Nothing to translate. | 翻訳するものがありません。 | 没有需要翻译的内容。 | 번역할 내용이 없습니다.
Enter the API key first. | 先にAPIキーを入力してください。 | 请先输入 API 密钥。 | 먼저 API 키를 입력하세요.
Enter the model name first. | 先にモデル名を入力してください。 | 请先输入模型名称。 | 먼저 모델 이름을 입력하세요.
Going back while running cancels it; partial results are still applied. | 実行中に戻るとキャンセルされます。途中までの結果は適用されます。 | 运行中返回会取消任务,已完成的部分结果仍会应用。 | 실행 중에 뒤로 가면 취소됩니다. 일부 결과는 그대로 적용됩니다.
Script Tools | スクリプトツール | 脚本工具 | 스크립트 도구
View archive contents | アーカイブの内容を表示 | 查看压缩包内容 | 아카이브 내용 보기
Archive Contents | アーカイブの内容 | 压缩包内容 | 아카이브 내용
Tap an image or text file name to Preview | 画像またはテキストのファイル名をタップするとプレビューします | 点按图片或文本文件名即可预览 | 이미지나 텍스트 파일 이름을 누르면 미리 볼 수 있어요
Inspect an archive or script: format, checksum, corrupt files, encryption and wrong code | アーカイブまたはスクリプトを検査: 形式、チェックサム、破損ファイル、暗号化、誤ったコード | 检查压缩包或脚本:格式、校验和、损坏文件、加密和错误编码 | 아카이브 또는 스크립트 검사: 형식, 체크섬, 손상된 파일, 암호화, 잘못된 코드
Archive / Script File | アーカイブ/スクリプトファイル | 压缩包/脚本文件 | 아카이브/스크립트 파일
Inspecting file… | ファイルを検査中… | 正在检查文件… | 파일 검사 중…
Pick an archive (VN or RPGM) or a script to inspect. Everything is checked offline on your device. | 検査するアーカイブ(VNまたはRPGM)かスクリプトを選択してください。すべてお使いの端末上でオフラインで確認されます。 | 请选择要检查的压缩包(VN 或 RPGM)或脚本。所有检查均在您的设备上离线完成。 | 검사할 아카이브(VN 또는 RPGM)나 스크립트를 선택하세요. 모든 검사는 기기에서 오프라인으로 진행됩니다.
Information | 情報 | 信息 | 정보
Inspection results | 検査結果 | 检查结果 | 검사 결과
Checksum | チェックサム | 校验和 | 체크섬
Check Integrity | 整合性チェック | 完整性检查 | 무결성 검사
Extracts every file in memory to look for corrupt files. May take long for big archives. | すべてのファイルをメモリ上で展開して破損ファイルを調べます。大きなアーカイブでは時間がかかる場合があります。 | 在内存中解压所有文件以查找损坏文件。大型压缩包可能需要较长时间。 | 모든 파일을 메모리에서 추출해 손상된 파일을 찾습니다. 큰 아카이브는 시간이 오래 걸릴 수 있습니다.
Checking files | ファイルを確認中 | 正在检查文件 | 파일 확인 중
Compute Checksum | チェックサムを計算 | 计算校验和 | 체크섬 계산
Computing checksum… | チェックサムを計算中… | 正在计算校验和… | 체크섬 계산 중…
Integrity check results | 整合性チェックの結果 | 完整性检查结果 | 무결성 검사 결과
Archive Tools | アーカイブツール | 压缩包工具 | 아카이브 도구
Unpack Archive | アーカイブを展開 | 解包压缩包 | 아카이브 풀기
The archive format is detected automatically, then extracted | アーカイブ形式を自動検出して展開します | 自动检测压缩包格式后解压 | 아카이브 형식을 자동으로 감지해 추출해요
Pack Archive | アーカイブを作成 | 打包压缩包 | 아카이브 만들기
Pick an archive format, then pack a folder | アーカイブ形式を選び、フォルダーをパックします | 选择压缩包格式,然后打包文件夹 | 아카이브 형식을 선택한 후 폴더를 묶어요
Export/import text and contents list, type detected automatically | テキストと内容リストのエクスポート/インポート(種類は自動検出) | 导出/导入文本和内容列表,类型自动检测 | 텍스트와 내용 목록 내보내기/가져오기(유형 자동 감지)
Engine List | エンジン一覧 | 引擎列表 | 엔진 목록
Unpack, pack archives and manage scripts per engine | エンジンごとにアーカイブの展開・作成とスクリプトの管理を行います | 按引擎解包、打包压缩包并管理脚本 | 엔진별로 아카이브 풀기/만들기 및 스크립트 관리
Script Contents List | スクリプト内容リスト | 脚本内容列表 | 스크립트 내용 목록
Write every file name inside an archive to a text file | アーカイブ内のすべてのファイル名をテキストファイルに書き出します | 将压缩包内所有文件名写入文本文件 | 아카이브 안의 모든 파일 이름을 텍스트 파일로 저장해요
Collect dialogue and choices from every script in a folder, type detected automatically | フォルダー内のすべてのスクリプトからセリフと選択肢を収集します(種類は自動検出) | 收集文件夹内所有脚本的对话和选项,类型自动检测 | 폴더 안의 모든 스크립트에서 대사와 선택지를 수집해요(유형 자동 감지)
Apply translations to every script in a folder, type detected automatically | フォルダー内のすべてのスクリプトに翻訳を適用します(種類は自動検出) | 将翻译应用到文件夹内所有脚本,类型自动检测 | 폴더 안의 모든 스크립트에 번역을 적용해요(유형 자동 감지)
Auto-detect | 自動検出 | 自动检测 | 자동 감지
Archive format | アーカイブ形式 | 压缩包格式 | 아카이브 형식
Choose archive format… | アーカイブ形式を選択… | 选择压缩包格式… | 아카이브 형식 선택…
Archive format not recognised. Try Engine List if you know the engine. | アーカイブ形式を認識できません。エンジンがわかる場合は「エンジン一覧」をお試しください。 | 无法识别压缩包格式。如果知道引擎,请尝试“引擎列表”。 | 아카이브 형식을 인식하지 못했어요. 엔진을 알고 있다면 '엔진 목록'을 이용해 보세요.
Decompile rpyc → rpy | rpyc → rpy をデコンパイル | 反编译 rpyc → rpy | rpyc → rpy 디컴파일
Export Script Text | スクリプトテキストをエクスポート | 导出脚本文本 | 스크립트 텍스트 내보내기
Import Script Text | スクリプトテキストをインポート | 导入脚本文本 | 스크립트 텍스트 가져오기
Decode nscript.dat | nscript.datをデコード | 解码 nscript.dat | nscript.dat 디코딩
Encode to nscript.dat | nscript.datにエンコード | 编码为 nscript.dat | nscript.dat로 인코딩
Archive Contents List | アーカイブ内容リスト | 压缩包内容列表 | 아카이브 내용 목록
Turn .rpyc files into readable, editable .rpy scripts | .rpycファイルを読み取り・編集可能な.rpyスクリプトに変換します | 将 .rpyc 文件转换为可读、可编辑的 .rpy 脚本 | .rpyc 파일을 읽고 편집할 수 있는 .rpy 스크립트로 변환해요
Turn nscript.dat into a readable 0.txt | nscript.datを読み取り可能な0.txtに変換します | 将 nscript.dat 转换为可读的 0.txt | nscript.dat를 읽을 수 있는 0.txt로 변환해요
Turn 0.txt back into nscript.dat | 0.txtをnscript.datに戻します | 将 0.txt 转换回 nscript.dat | 0.txt를 다시 nscript.dat로 변환해요
Save the names and sizes of the files inside an archive as text | アーカイブ内のファイルの名前とサイズをテキストとして保存します | 将压缩包内文件的名称和大小保存为文本 | 아카이브 안 파일의 이름과 크기를 텍스트로 저장해요
0.txt scripts | 0.txtスクリプト | 0.txt 脚本 | 0.txt 스크립트
scene .dat | シーン .dat | 场景 .dat | 씬 .dat
.bin scripts | .binスクリプト | .bin 脚本 | .bin 스크립트
extension-less scripts | 拡張子なしのスクリプト | 无扩展名脚本 | 확장자 없는 스크립트
scripts | スクリプト | 脚本 | 스크립트
Game folder (with .rpyc) | ゲームフォルダー(.rpycを含む) | 游戏文件夹(含 .rpyc) | 게임 폴더(.rpyc 포함)
Unpacked folder (with scripts) | 展開済みフォルダー(スクリプトを含む) | 已解包文件夹(含脚本) | 추출된 폴더(스크립트 포함)
Unpacked folder (with nscript.dat / 0.txt) | 展開済みフォルダー(nscript.dat / 0.txtを含む) | 已解包文件夹(含 nscript.dat / 0.txt) | 추출된 폴더(nscript.dat / 0.txt 포함)
No .rpyc files in this folder. | このフォルダーに.rpycファイルがありません。 | 此文件夹中没有 .rpyc 文件。 | 이 폴더에 .rpyc 파일이 없어요.
nscript.dat was not found in this folder. | このフォルダーにnscript.datが見つかりませんでした。 | 在此文件夹中未找到 nscript.dat。 | 이 폴더에서 nscript.dat를 찾지 못했어요.
0.txt / 00.txt was not found in this folder. | このフォルダーに0.txt / 00.txtが見つかりませんでした。 | 在此文件夹中未找到 0.txt / 00.txt。 | 이 폴더에서 0.txt / 00.txt를 찾지 못했어요.
No recognised script files in this folder. | このフォルダーに認識できるスクリプトファイルがありません。 | 此文件夹中没有可识别的脚本文件。 | 이 폴더에 인식할 수 있는 스크립트 파일이 없어요.
Result: 0.txt (original text, game encoding). Use Export Script Text to translate it. | 結果: 0.txt(原文テキスト、ゲームの文字コード)。翻訳するには「スクリプトテキストをエクスポート」を使用してください。 | 结果:0.txt(原始文本,游戏编码)。如需翻译,请使用“导出脚本文本”。 | 결과: 0.txt(원문 텍스트, 게임 인코딩). 번역하려면 '스크립트 텍스트 내보내기'를 사용하세요.
Result: nscript.dat. Copy it into the game folder in place of the old one. | 結果: nscript.dat。ゲームフォルダー内の古いファイルと置き換えてコピーしてください。 | 结果:nscript.dat。请将其复制到游戏文件夹中,替换旧文件。 | 결과: nscript.dat. 게임 폴더의 기존 파일을 대체하도록 복사하세요.
Result: <archive name>.txt with the size and name of every file. | 結果: <archive name>.txt(すべてのファイルのサイズと名前を記載)。 | 结果:<archive name>.txt,包含每个文件的大小和名称。 | 결과: <archive name>.txt (모든 파일의 크기와 이름 포함).
Decompile | デコンパイル | 反编译 | 디컴파일
Export Text | テキストをエクスポート | 导出文本 | 텍스트 내보내기
Import Text | テキストをインポート | 导入文本 | 텍스트 가져오기
Decode | デコード | 解码 | 디코딩
Encode | エンコード | 编码 | 인코딩
Save List | リストを保存 | 保存列表 | 목록 저장
Export finished | エクスポート完了 | 导出完成 | 내보내기 완료
Import finished | インポート完了 | 导入完成 | 가져오기 완료
Decompilation finished | デコンパイル完了 | 反编译完成 | 디컴파일 완료
Decode finished | デコード完了 | 解码完成 | 디코딩 완료
Encode finished | エンコード完了 | 编码完成 | 인코딩 완료
List saved | リストを保存しました | 列表已保存 | 목록을 저장했어요
Texts exported | テキストをエクスポートしました | 文本已导出 | 텍스트를 내보냈어요
Texts replaced | テキストを置き換えました | 文本已替换 | 텍스트를 교체했어요
Files decompiled | ファイルをデコンパイルしました | 文件已反编译 | 파일을 디컴파일했어요
Files listed | ファイルを一覧にしました | 文件已列出 | 파일을 목록으로 만들었어요
Succeeded | 成功 | 成功 | 성공
Translation file (CSV/TXT/JSON) | 翻訳ファイル(CSV/TXT/JSON) | 翻译文件(CSV/TXT/JSON) | 번역 파일(CSV/TXT/JSON)
File format | ファイル形式 | 文件格式 | 파일 형식
script_translation | script_translation | script_translation | script_translation
No text could be collected from these files. | これらのファイルからテキストを収集できませんでした。 | 无法从这些文件中收集文本。 | 이 파일에서 텍스트를 수집하지 못했어요.
The translation file is empty or its format is not recognised. | 翻訳ファイルが空か、形式を認識できません。 | 翻译文件为空,或格式无法识别。 | 번역 파일이 비어 있거나 형식을 인식하지 못했어요.
No entries matched the scripts in this folder. | このフォルダーのスクリプトに一致するエントリーがありません。 | 没有与此文件夹中的脚本匹配的条目。 | 이 폴더의 스크립트와 일치하는 항목이 없어요.
This file already looks like plain text, not an encrypted nscript.dat. | このファイルは暗号化されたnscript.datではなく、すでにプレーンテキストのようです。 | 此文件看起来已是纯文本,不是加密的 nscript.dat。 | 이 파일은 암호화된 nscript.dat가 아니라 이미 일반 텍스트인 것 같아요.
Pick an archive that contains files first. | 先にファイルを含むアーカイブを選択してください。 | 请先选择包含文件的压缩包。 | 먼저 파일이 들어 있는 아카이브를 선택하세요.
Guide | ガイド | 指南 | 가이드
How to use, Q&A and troubleshooting | 使い方、Q&A、トラブルシューティング | 使用方法、问答与故障排除 | 사용법, Q&A, 문제 해결
How to Use | 使い方 | 使用方法 | 사용 방법
A complete guide to every feature | すべての機能の詳しいガイド | 每项功能的完整指南 | 모든 기능에 대한 상세 가이드
Questions and answers on how the features work | 各機能の仕組みに関するQ&A | 关于各项功能原理的问答 | 기능 작동 방식에 대한 Q&A
Sources and references used | 使用した情報源と参考資料 | 使用的来源与参考资料 | 사용한 출처와 참고 자료
About | アプリについて | 关于 | 정보
Developer Contact and Report a Problem | 開発者への連絡と問題の報告 | 联系开发者并报告问题 | 개발자 연락 및 문제 신고
Main reference for archive and script structures: PFS, XP3, CatSystem 2, Yu-Ris, Escu:de, Softpal, Circus, HexenHaus, Itufuru, BGI, Favorite, WillPlus, Silky, EntisGLS, QLIE, NScripter and more. | アーカイブとスクリプト構造の主要な参考資料: PFS、XP3、CatSystem 2、Yu-Ris、Escu:de、Softpal、Circus、HexenHaus、Itufuru、BGI、Favorite、WillPlus、Silky、EntisGLS、QLIE、NScripterなど。 | 压缩包与脚本结构的主要参考资料:PFS、XP3、CatSystem 2、Yu-Ris、Escu:de、Softpal、Circus、HexenHaus、Itufuru、BGI、Favorite、WillPlus、Silky、EntisGLS、QLIE、NScripter 等。 | 아카이브와 스크립트 구조의 주요 참고 자료: PFS, XP3, CatSystem 2, Yu-Ris, Escu:de, Softpal, Circus, HexenHaus, Itufuru, BGI, Favorite, WillPlus, Silky, EntisGLS, QLIE, NScripter 등.
Cross-check for visual novel archive formats (Majiro, Circus, Softpal, EntisGLS NOA and others), including the ERISA/BSHF implementation. | ビジュアルノベルのアーカイブ形式(Majiro、Circus、Softpal、EntisGLS NOAなど)の照合用資料。ERISA/BSHFの実装を含みます。 | 用于交叉核对视觉小说压缩包格式(Majiro、Circus、Softpal、EntisGLS NOA 等),包括 ERISA/BSHF 的实现。 | 비주얼 노벨 아카이브 형식(Majiro, Circus, Softpal, EntisGLS NOA 등) 교차 확인용 자료이며 ERISA/BSHF 구현을 포함합니다.
Visual novel archive decoders; reference for the checksum, BSHF and ERISA-N of EntisGLS NOA archives. | ビジュアルノベルのアーカイブデコーダー。EntisGLS NOAアーカイブのチェックサム、BSHF、ERISA-Nの参考資料。 | 视觉小说压缩包解码器;EntisGLS NOA 压缩包的校验和、BSHF 和 ERISA-N 的参考资料。 | 비주얼 노벨 아카이브 디코더. EntisGLS NOA 아카이브의 체크섬, BSHF, ERISA-N 참고 자료.
Pack/unpack tool for EntisGLS NOA archives; reference for compression and encryption options. | EntisGLS NOAアーカイブのパック/展開ツール。圧縮と暗号化オプションの参考資料。 | EntisGLS NOA 压缩包的打包/解包工具;压缩和加密选项的参考资料。 | EntisGLS NOA 아카이브용 묶기/풀기 도구. 압축 및 암호화 옵션 참고 자료.
Reference for the header, directory and encode types of EntisGLS NOA archives. | EntisGLS NOAアーカイブのヘッダー、ディレクトリ、エンコード種別の参考資料。 | EntisGLS NOA 压缩包的头部、目录和编码类型的参考资料。 | EntisGLS NOA 아카이브의 헤더, 디렉터리, 인코딩 유형 참고 자료.
CSXTool/CSXToolPlus: reference for exporting and importing EntisGLS .csx script text. | CSXTool/CSXToolPlus: EntisGLSの.csxスクリプトテキストのエクスポート/インポートの参考資料。 | CSXTool/CSXToolPlus:导出和导入 EntisGLS .csx 脚本文本的参考资料。 | CSXTool/CSXToolPlus: EntisGLS .csx 스크립트 텍스트 내보내기/가져오기 참고 자료.
Unpack/repack tool for NeXAS PAC archives; starting point for variants. | NeXAS PACアーカイブの展開/再パックツール。派生バージョンの出発点。 | NeXAS PAC 压缩包的解包/重新打包工具;各变体的起点。 | NeXAS PAC 아카이브 풀기/다시 묶기 도구. 변형 버전의 출발점.
Unpack/repack for the GIGA NeXAS variant, including compression choice (no/zlib/zstd). | GIGA NeXAS派生版の展開/再パック(圧縮の選択 なし/zlib/zstd を含む)。 | GIGA NeXAS 变体的解包/重新打包,包括压缩方式选择(无/zlib/zstd)。 | GIGA NeXAS 변형 버전용 풀기/다시 묶기이며 압축 선택(없음/zlib/zstd)을 포함합니다.
Reference for the NeXAS PAC structure (header, index, Huffman) and the script text format. | NeXAS PACの構造(ヘッダー、インデックス、Huffman)とスクリプトテキスト形式の参考資料。 | NeXAS PAC 结构(头部、索引、Huffman)及脚本文本格式的参考资料。 | NeXAS PAC 구조(헤더, 인덱스, Huffman)와 스크립트 텍스트 형식 참고 자료.
Reference for config and scripts of newer NeXAS versions. | 新しいバージョンのNeXASの設定とスクリプトの参考資料。 | 较新版本 NeXAS 的配置和脚本的参考资料。 | 최신 버전 NeXAS의 설정 및 스크립트 참고 자료.
Reference for converting NeXAS GIGA/Entergram data to JSON. | NeXAS GIGA/Entergramのデータを JSON に変換するための参考資料。 | 将 NeXAS GIGA/Entergram 数据转换为 JSON 的参考资料。 | NeXAS GIGA/Entergram 데이터를 JSON으로 변환하기 위한 참고 자료.
Reference for dumping/importing NeXAS BINU8 and DATU8 strings. | NeXAS BINU8とDATU8の文字列のダンプ/インポートの参考資料。 | 导出/导入 NeXAS BINU8 和 DATU8 字符串的参考资料。 | NeXAS BINU8 및 DATU8 문자열 덤프/가져오기 참고 자료.
Reference for the NeXAS PAC index Huffman decoder. | NeXAS PACインデックスのHuffmanデコーダーの参考資料。 | NeXAS PAC 索引 Huffman 解码器的参考资料。 | NeXAS PAC 인덱스 Huffman 디코더 참고 자료.
Catalogue of NeXAS projects (nexas-datu8, NeXAS_SPM_VIEWER, map_format_explorer). | NeXASプロジェクトのカタログ(nexas-datu8、NeXAS_SPM_VIEWER、map_format_explorer)。 | NeXAS 项目目录(nexas-datu8、NeXAS_SPM_VIEWER、map_format_explorer)。 | NeXAS 프로젝트 목록(nexas-datu8, NeXAS_SPM_VIEWER, map_format_explorer).
Keyless Google Translate frontend for Online Translation. | オンライン翻訳用のキー不要なGoogle翻訳フロントエンド。 | 用于在线翻译的免密钥 Google 翻译前端。 | 온라인 번역용 키가 필요 없는 Google 번역 프런트엔드.
Google Translate v2 API documentation. | Google翻訳 v2 APIのドキュメント。 | Google 翻译 v2 API 文档。 | Google 번역 v2 API 문서.
DeepL API documentation. | DeepL APIのドキュメント。 | DeepL API 文档。 | DeepL API 문서.
Gemini API documentation. | Gemini APIのドキュメント。 | Gemini API 文档。 | Gemini API 문서.
OpenAI API documentation. | OpenAI APIのドキュメント。 | OpenAI API 文档。 | OpenAI API 문서.
Collection of VN translation tools, including EntisDecryptTool (archive key from the IDR_COTOMI resource). | EntisDecryptToolを含むVN翻訳ツール集(IDR_COTOMIリソースからのアーカイブキー)。 | VN 翻译工具合集,包括 EntisDecryptTool(来自 IDR_COTOMI 资源的压缩包密钥)。 | EntisDecryptTool을 포함한 VN 번역 도구 모음(IDR_COTOMI 리소스의 아카이브 키).
Reference for the Favorite/FVP archive and script formats. | Favorite/FVPのアーカイブとスクリプト形式の参考資料。 | Favorite/FVP 压缩包和脚本格式的参考资料。 | Favorite/FVP 아카이브 및 스크립트 형식 참고 자료.
Reference for WillPlus/AdvHD .ws2 scripts. | WillPlus/AdvHDの.ws2スクリプトの参考資料。 | WillPlus/AdvHD .ws2 脚本的参考资料。 | WillPlus/AdvHD .ws2 스크립트 참고 자료.
Collection of visual novel tools, reference for archive and script structures. | ビジュアルノベルツール集。アーカイブとスクリプト構造の参考資料。 | 视觉小说工具合集,压缩包和脚本结构的参考资料。 | 비주얼 노벨 도구 모음. 아카이브와 스크립트 구조 참고 자료.
Visual novel pack/unpack tools, cross-check for archive structures. | ビジュアルノベルのパック/展開ツール。アーカイブ構造の照合用。 | 视觉小说打包/解包工具,用于交叉核对压缩包结构。 | 비주얼 노벨 묶기/풀기 도구. 아카이브 구조 교차 확인용.
Visual novel unpack tools, cross-check for archive structures. | ビジュアルノベルの展開ツール。アーカイブ構造の照合用。 | 视觉小说解包工具,用于交叉核对压缩包结构。 | 비주얼 노벨 풀기 도구. 아카이브 구조 교차 확인용.
Reference for the Yu-Ris YPF archive format. | Yu-Ris YPFアーカイブ形式の参考資料。 | Yu-Ris YPF 压缩包格式的参考资料。 | Yu-Ris YPF 아카이브 형식 참고 자료.
Reference for visual novel archive and script handling. | ビジュアルノベルのアーカイブとスクリプト処理の参考資料。 | 视觉小说压缩包和脚本处理的参考资料。 | 비주얼 노벨 아카이브 및 스크립트 처리 참고 자료.
Reference for the SiglusEngine Scene.pck, Gameexe.dat, exe key and scene structure. | SiglusEngineのScene.pck、Gameexe.dat、exeキー、シーン構造の参考資料。 | SiglusEngine 的 Scene.pck、Gameexe.dat、exe 密钥和场景结构的参考资料。 | SiglusEngine의 Scene.pck, Gameexe.dat, exe 키, 씬 구조 참고 자료.
Collection of SiglusEngine tools and docs (Scene.pck, Gameexe.dat, OVK). | SiglusEngineのツールとドキュメント集(Scene.pck、Gameexe.dat、OVK)。 | SiglusEngine 工具和文档合集(Scene.pck、Gameexe.dat、OVK)。 | SiglusEngine 도구 및 문서 모음(Scene.pck, Gameexe.dat, OVK).
Cross-check for SiglusEngine Scene.pck and Gameexe.dat unpacking behaviour. | SiglusEngineのScene.pckとGameexe.datの展開動作の照合用。 | 用于交叉核对 SiglusEngine Scene.pck 和 Gameexe.dat 的解包行为。 | SiglusEngine Scene.pck 및 Gameexe.dat 풀기 동작 교차 확인용.
Reference for decompiling Ren'Py .rpyc into .rpy (MIT licence). The rpyc → rpy feature in FuruArc is a partial port of this project. | Ren'Pyの.rpycを.rpyにデコンパイルするための参考資料(MITライセンス)。FuruArcのrpyc → rpy機能は、このプロジェクトの部分的な移植です。 | 将 Ren'Py .rpyc 反编译为 .rpy 的参考资料(MIT 许可证)。FuruArc 的 rpyc → rpy 功能是该项目的部分移植。 | Ren'Py .rpyc를 .rpy로 디컴파일하기 위한 참고 자료(MIT 라이선스). FuruArc의 rpyc → rpy 기능은 이 프로젝트를 부분적으로 이식한 것입니다.
Java port of the LAME MP3 encoder (LGPL v3). Included as source code inside the app for MP3 output. | LAME MP3エンコーダーのJava移植版(LGPL v3)。MP3出力のためにソースコードとしてアプリ内に含まれています。 | LAME MP3 编码器的 Java 移植版(LGPL v3)。以源代码形式包含在应用内,用于 MP3 输出。 | LAME MP3 인코더의 Java 포팅(LGPL v3). MP3 출력을 위해 소스 코드 형태로 앱에 포함되어 있습니다.
Java port of Xiph.Org libogg/libvorbis (BSD licence). Included as source code for OGG Vorbis output. | Xiph.Org libogg/libvorbisのJava移植版(BSDライセンス)。OGG Vorbis出力のためにソースコードとして含まれています。 | Xiph.Org libogg/libvorbis 的 Java 移植版(BSD 许可证)。以源代码形式包含,用于 OGG Vorbis 输出。 | Xiph.Org libogg/libvorbis의 Java 포팅(BSD 라이선스). OGG Vorbis 출력을 위해 소스 코드 형태로 포함되어 있습니다.
Official engine documentation, used as a reference for the .rpy script and RPA archive formats. | .rpyスクリプトとRPAアーカイブ形式の参考として使用した公式エンジンドキュメント。 | 官方引擎文档,用作 .rpy 脚本和 RPA 压缩包格式的参考。 | .rpy 스크립트와 RPA 아카이브 형식의 참고 자료로 사용한 공식 엔진 문서.
FuruArc developer | FuruArc開発者 | FuruArc 开发者 | FuruArc 개발자
Contact | 連絡先 | 联系方式 | 연락처
Collaboration | コラボレーション | 合作 | 협업
Thanks to Furukammi Team for helping with the development of the app | アプリの開発にご協力いただいたFurukammi Teamに感謝します | 感谢 Furukammi Team 对应用开发的帮助 | 앱 개발에 도움을 준 Furukammi Team에 감사드립니다
Visit website | ウェブサイトを開く | 访问网站 | 웹사이트 방문
Donation | 寄付 | 捐赠 | 후원
Your support helps further development. Thank you! | 皆さまのご支援が今後の開発の助けになります。ありがとうございます! | 您的支持有助于应用的后续开发。谢谢! | 여러분의 후원은 앞으로의 개발에 큰 힘이 됩니다. 감사합니다!
No app can open this link | このリンクを開けるアプリがありません | 没有可打开此链接的应用 | 이 링크를 열 수 있는 앱이 없습니다
Troubleshooting | トラブルシューティング | 故障排除 | 문제 해결
Fixes for common errors and problems | よくあるエラーや問題の対処法 | 常见错误和问题的解决方法 | 자주 발생하는 오류와 문제의 해결 방법
Report a Problem | 問題を報告 | 报告问题 | 문제 신고
Include the last process log | 直近の処理ログを含める | 包含最近的处理日志 | 마지막 처리 로그 포함
Send report by email | メールでレポートを送信 | 通过邮件发送报告 | 이메일로 신고 보내기
FuruArc problem report | FuruArc 問題レポート | FuruArc 问题报告 | FuruArc 문제 신고
Describe the problem (steps taken, game/engine, error message): | 問題の内容を記入してください(行った操作、ゲーム/エンジン、エラーメッセージ): | 请描述问题(操作步骤、游戏/引擎、错误信息): | 문제를 설명해 주세요(수행한 작업, 게임/엔진, 오류 메시지):
No email app found | メールアプリが見つかりません | 未找到邮件应用 | 이메일 앱을 찾을 수 없습니다
Licences and Thanks | ライセンスと謝辞 | 许可证与致谢 | 라이선스 및 감사의 말
{0} problems · {1} warnings | 問題 {0} 件 · 警告 {1} 件 | {0} 个问题 · {1} 个警告 | 문제 {0}개 · 경고 {1}개
{0} files not checked yet (checked in batches of 5000). | 未チェックのファイルが {0} 件あります (5000 件ずつ順次チェックします)。 | 还有 {0} 个文件未检查 (每批检查 5000 个)。 | 아직 확인하지 않은 파일이 {0}개 있습니다 (5000개씩 나눠서 확인합니다).
{0} — {1} files ({2}) | {0} — {1} 個のファイル ({2}) | {0} — {1} 个文件 ({2}) | {0} — 파일 {1}개 ({2})
Failed: {0} | 失敗: {0} | 失败: {0} | 실패: {0}
Folder contents: Audio {0} files ({1}) · Images {2} files ({3}) · Video {4} files ({5}) · Unrecognized {6} files | フォルダの内容: 音声 {0} 件 ({1}) · 画像 {2} 件 ({3}) · 動画 {4} 件 ({5}) · 未認識 {6} 件 | 文件夹内容: 音频 {0} 个 ({1}) · 图片 {2} 个 ({3}) · 视频 {4} 个 ({5}) · 无法识别 {6} 个 | 폴더 내용: 오디오 {0}개 ({1}) · 이미지 {2}개 ({3}) · 동영상 {4}개 ({5}) · 인식 불가 {6}개
Folder: only {0} files. The subfolder structure is kept in the output folder. | フォルダ: {0} 個のファイルのみ。サブフォルダ構造は出力フォルダにそのまま保持されます。 | 文件夹: 仅 {0} 个文件。子文件夹结构将保留在输出文件夹中。 | 폴더: 파일 {0}개뿐입니다. 하위 폴더 구조는 출력 폴더에 그대로 유지됩니다.
Discard larger results ({0}) | 大きくなった結果を破棄 ({0}) | 丢弃变大的结果 ({0}) | 더 커진 결과 버리기 ({0})
Source Extensions ({0}/{1}) | 対象の拡張子 ({0}/{1}) | 源扩展名 ({0}/{1}) | 원본 확장자 ({0}/{1})
{0}: {1} file(s), {2} → {3} ({4}) | {0}: {1} 個のファイル, {2} → {3} ({4}) | {0}: {1} 个文件, {2} → {3} ({4}) | {0}: 파일 {1}개, {2} → {3} ({4})
{0} parts selected | {0} 個のパートを選択中 | 已选择 {0} 个分卷 | 파트 {0}개 선택됨
Missing parts: number {0}. | 不足しているパート: {0} 番。 | 缺少的分卷: 第 {0} 号。 | 누락된 파트: {0}번.
{0} files renamed, {1} failed and were restored to their old names. | {0} 個のファイルの名前を変更しましたが、{1} 個は失敗したため元の名前に戻しました。 | 已重命名 {0} 个文件, {1} 个失败并已恢复为原名称。 | 파일 {0}개의 이름을 바꿨고, {1}개는 실패하여 원래 이름으로 복원했습니다.
Join {0} sets | {0} セットを結合 | 合并 {0} 组 | {0}개 세트 합치기
{0} duplicate groups · {1} extra files · {2} can be saved | 重複グループ {0} 件 · 余分なファイル {1} 件 · {2} 節約可能 | {0} 个重复组 · {1} 个多余文件 · 可节省 {2} | 중복 그룹 {0}개 · 추가 파일 {1}개 · {2} 절약 가능
Done: {0} files deleted. | 完了: {0} 個のファイルを削除しました。 | 完成: 已删除 {0} 个文件。 | 완료: 파일 {0}개를 삭제했습니다.
Non-ASCII names: {0} | 非 ASCII の名前: {0} | 非 ASCII 名称: {0} | 비ASCII 이름: {0}
Checking references in text files… ({0}/{1}) | テキストファイル内の参照を確認中… ({0}/{1}) | 正在检查文本文件中的引用… ({0}/{1}) | 텍스트 파일의 참조를 확인하는 중… ({0}/{1})
Original copies of the edited text files will be kept in the Backup Folder ({0}). File and folder names are recorded in rename_mapping.json so they can be restored. | 編集したテキストファイルの元のコピーはバックアップフォルダ ({0}) に保存されます。ファイル名とフォルダ名は rename_mapping.json に記録されるため、元に戻せます。 | 已编辑文本文件的原始副本将保存在备份文件夹 ({0}) 中。文件和文件夹名称会记录在 rename_mapping.json 中, 以便还原。 | 편집한 텍스트 파일의 원본 사본은 백업 폴더 ({0})에 보관됩니다. 파일 및 폴더 이름은 rename_mapping.json에 기록되어 복원할 수 있습니다.
Restoring file names… ({0}/{1}) | ファイル名を復元中… ({0}/{1}) | 正在还原文件名… ({0}/{1}) | 파일 이름을 복원하는 중… ({0}/{1})
Restored: {0} files, {1} folders, {2} text files. | 復元しました: ファイル {0} 件、フォルダ {1} 件、テキストファイル {2} 件。 | 已还原: {0} 个文件, {1} 个文件夹, {2} 个文本文件。 | 복원됨: 파일 {0}개, 폴더 {1}개, 텍스트 파일 {2}개.
Translating {0} / {1}… | 翻訳中 {0} / {1}… | 正在翻译 {0} / {1}… | 번역 중 {0} / {1}…
{0} term(s) added. Review them and remove any that are wrong. | {0} 件の用語を追加しました。確認して、誤りがあれば削除してください。 | 已添加 {0} 个术语。请检查并删除不正确的术语。 | 용어 {0}개를 추가했습니다. 확인한 후 잘못된 것은 삭제하세요.
Done: {0} item(s) changed in {1} plugin file(s). | 完了: {1} 個のプラグインファイルで {0} 件を変更しました。 | 完成: 在 {1} 个插件文件中修改了 {0} 项。 | 완료: 플러그인 파일 {1}개에서 {0}개 항목을 변경했습니다.
Plugin "{0}" is already in the list. | プラグイン "{0}" は既にリストにあります。 | 插件 "{0}" 已在列表中。 | 플러그인 "{0}"은(는) 이미 목록에 있습니다.
Profile "{0}" applied ({1} plugin(s) changed). | プロファイル "{0}" を適用しました (プラグイン {1} 件を変更)。 | 已应用配置 "{0}" (更改了 {1} 个插件)。 | 프로필 "{0}"을(를) 적용했습니다 (플러그인 {1}개 변경됨).
Plugin name appears again (positions {0} and {1}) but one of them is disabled; usually harmless. | プラグイン名が重複しています (位置 {0} と {1}) が、片方は無効です。通常は問題ありません。 | 插件名称重复出现 (位置 {0} 和 {1}), 但其中一个已禁用; 通常无影响。 | 플러그인 이름이 다시 나타나지만 (위치 {0} 및 {1}) 하나는 비활성화되어 있습니다. 보통은 문제없습니다.
Needs base plugin "{0}" (@base) but it is not in the list. | ベースプラグイン "{0}" (@base) が必要ですが、リストにありません。 | 需要基础插件 "{0}" (@base), 但列表中没有。 | 기본 플러그인 "{0}"(@base)이(가) 필요하지만 목록에 없습니다.
Page {0} of {1} (50 KB/page) | {0} / {1} ページ (1 ページ 50 KB) | 第 {0} 页, 共 {1} 页 (每页 50 KB) | {0} / {1} 페이지 (페이지당 50 KB)
Content differs: {0} | 内容が異なります: {0} | 内容不同: {0} | 내용이 다릅니다: {0}
Done: {0} texts written to {1} | 完了: {0} 件のテキストを {1} に書き込みました | 完成: 已将 {0} 条文本写入 {1} | 완료: 텍스트 {0}개를 {1}에 기록했습니다
Encoded: {0} → {1} | エンコード: {0} → {1} | 已编码: {0} → {1} | 인코딩: {0} → {1}
Scanning archives ({0}/{1}): {2} | アーカイブをスキャン中 ({0}/{1}): {2} | 正在扫描压缩包 ({0}/{1}): {2} | 아카이브 검사 중 ({0}/{1}): {2}
Search failed: {0} | 検索に失敗しました: {0} | 搜索失败: {0} | 검색 실패: {0}
Create an archive from a folder | フォルダからアーカイブを作成 | 从文件夹创建压缩包 | 폴더로 아카이브 만들기
Archive File | アーカイブファイル | 压缩包文件 | 아카이브 파일
Files | ファイル | 文件 | 파일
Create Archive | アーカイブを作成 | 创建压缩包 | 아카이브 만들기
English | English | English | English
Teal | ティール | 青绿色 | 청록색
Yellow | イエロー | 黄色 | 노란색
Cancelled | キャンセルしました | 已取消 | 취소됨
FAILED {0}: {1} | 失敗 {0}: {1} | 失败 {0}: {1} | 실패 {0}: {1}
Done: {0} bytes ({1} s) | 完了: {0} バイト ({1} 秒) | 完成: {0} 字节 ({1} 秒) | 완료: {0}바이트 ({1}초)
Keep going | 続行 | 继续 | 계속하기
If the file already exists | ファイルが既に存在する場合 | 如果文件已存在 | 파일이 이미 있는 경우
Finished | 完了 | 已完成 | 완료
Skipped | スキップしました | 已跳过 | 건너뜀
Log copied | ログをコピーしました | 日志已复制 | 로그를 복사했습니다
Settings saved successfully | 設定を保存しました | 设置保存成功 | 설정을 저장했습니다
Display settings | 表示設定 | 显示设置 | 표시 설정
"""

    const val T3 = """
Used when no output folder is chosen | 出力フォルダが未選択のときに使用されます | 未选择输出文件夹时使用 | 출력 폴더를 선택하지 않았을 때 사용됩니다
Prevents the screen from turning off during a process | 処理中に画面がオフになるのを防ぎます | 处理过程中防止屏幕熄灭 | 작업 중 화면이 꺼지지 않게 합니다
Extraction check | 展開チェック | 解包检查 | 풀기 검사
File content checksum (Adler32/CRC32) | ファイル内容のチェックサム (Adler32/CRC32) | 文件内容校验和 (Adler32/CRC32) | 파일 내용 체크섬 (Adler32/CRC32)
A checksum mismatch can mean a wrong XOR key or a corrupted file. | チェックサムの不一致は、XOR キーの誤りまたはファイルの破損を示している可能性があります。 | 校验和不匹配可能意味着 XOR 密钥错误或文件已损坏。 | 체크섬이 일치하지 않으면 XOR 키가 잘못되었거나 파일이 손상되었을 수 있습니다.
Cannot preview this file | このファイルはプレビューできません | 无法预览此文件 | 이 파일은 미리 볼 수 없습니다
Clear results | 結果をクリア | 清除结果 | 결과 지우기
Extract the contents of a .{0} archive | .{0} アーカイブの内容を展開 | 解包 .{0} 压缩包的内容 | .{0} 아카이브의 내용 풀기
Assets, translation data, and save cheats for RPG Maker | RPG Maker のアセット、翻訳データ、セーブチート | RPG Maker 的资源、翻译数据和存档修改 | RPG Maker용 에셋, 번역 데이터, 세이브 치트
Export a save file to edit its values, then import it back | セーブファイルをエクスポートして値を編集し、再度インポートします | 导出存档文件以编辑数值, 然后再导入回去 | 세이브 파일을 내보내 값을 편집한 뒤 다시 가져옵니다
Encrypt images and audio into .png_ .ogg_ .m4a_ | 画像と音声を .png_ .ogg_ .m4a_ に暗号化 | 将图片和音频加密为 .png_ .ogg_ .m4a_ | 이미지와 오디오를 .png_ .ogg_ .m4a_로 암호화
Turn a save file into an editable JSON file | セーブファイルを編集可能な JSON ファイルに変換 | 将存档文件转换为可编辑的 JSON 文件 | 세이브 파일을 편집 가능한 JSON 파일로 변환
Asset File(s) | アセットファイル | 资源文件 | 에셋 파일
general | 一般 | 常规 | 일반
Items | アイテム | 物品 | 아이템
vars | 変数 | 变量 | 변수
No value was changed | 値は変更されていません | 未更改任何值 | 변경된 값이 없습니다
{0} files · {1} | {0} 個のファイル · {1} | {0} 个文件 · {1} | 파일 {0}개 · {1}
Generate random key | ランダムキーを生成 | 生成随机密钥 | 무작위 키 생성
Export | エクスポート | 导出 | 내보내기
Edited JSON file | 編集済み JSON ファイル | 已编辑的 JSON 文件 | 편집된 JSON 파일
Edit values (gold, items, variables...) in a text editor, keeping the JSON valid. | 値 (所持金、アイテム、変数など) をテキストエディタで編集します。JSON の形式は正しく保ってください。 | 在文本编辑器中编辑数值 (金币、物品、变量等), 并保持 JSON 有效。 | 텍스트 편집기에서 값(골드, 아이템, 변수 등)을 편집하세요. JSON 형식은 올바르게 유지해야 합니다.
Save created | セーブを作成しました | 已创建存档 | 세이브를 만들었습니다
No game data files (Map001.json, Actors.json, ...) found in this folder | このフォルダにゲームデータファイル (Map001.json、Actors.json など) が見つかりません | 在此文件夹中未找到游戏数据文件 (Map001.json, Actors.json, ...) | 이 폴더에서 게임 데이터 파일(Map001.json, Actors.json 등)을 찾을 수 없습니다
Encrypting {0} files | {0} 個のファイルを暗号化中 | 正在加密 {0} 个文件 | 파일 {0}개 암호화 중
Written: {0} | 書き込み完了: {0} | 已写入: {0} | 기록됨: {0}
Choose the game data folder so items, characters, variables and switches show their real names. | ゲームデータフォルダを選択すると、アイテム、キャラクター、変数、スイッチが実際の名前で表示されます。 | 选择游戏数据文件夹后, 物品、角色、变量和开关将显示真实名称。 | 게임 데이터 폴더를 선택하면 아이템, 캐릭터, 변수, 스위치가 실제 이름으로 표시됩니다.
Value | 値 | 值 | 값
Only rows that match the current search and filter are changed. Press Apply afterwards to write them. | 現在の検索とフィルターに一致する行のみが変更されます。変更後に適用を押して書き込んでください。 | 仅更改符合当前搜索和筛选条件的行。之后请点击应用以写入。 | 현재 검색 및 필터와 일치하는 행만 변경됩니다. 이후 적용을 눌러 기록하세요.
Not found in game | ゲーム内に見つかりません | 在游戏中未找到 | 게임에서 찾을 수 없음
Keep control codes such as \C[2], \N[1] and \V[3] in the translation; imports that change them are reported. | \C[2]、\N[1]、\V[3] などの制御文字は翻訳にそのまま残してください。これらを変更するインポートは報告されます。 | 请在译文中保留 \C[2]、\N[1]、\V[3] 等控制代码; 修改了这些代码的导入会被报告。 | \C[2], \N[1], \V[3] 같은 제어 코드는 번역문에 그대로 유지하세요. 이를 변경하는 가져오기는 보고됩니다.
No images to preview | プレビューする画像がありません | 没有可预览的图片 | 미리 볼 이미지가 없습니다
Warning: unexpected value type at: {0} | 警告: 予期しない値の型があります: {0} | 警告: 此处存在意外的值类型: {0} | 경고: 예상치 못한 값 형식: {0}
Text / Draft File | テキスト / ドラフトファイル | 文本 / 草稿文件 | 텍스트 / 초안 파일
Original Text | 原文 | 原文 | 원문
Draft loaded: {0} of {1} filled | ドラフトを読み込みました: {1} 件中 {0} 件入力済み | 已加载草稿: 已填写 {0} / {1} | 초안을 불러왔습니다: {1}개 중 {0}개 입력됨
Translation file written: {0} | 翻訳ファイルを書き込みました: {0} | 已写入翻译文件: {0} | 번역 파일을 기록했습니다: {0}
First letter of translations | 翻訳の先頭文字 | 译文的首字母 | 번역문의 첫 글자
Don't cut sentences (break lines only at spaces) | 文を途中で切らない (スペースの位置でのみ改行) | 不截断句子 (仅在空格处换行) | 문장을 자르지 않기 (공백에서만 줄바꿈)
Ignore upper/lower case | 大文字と小文字を区別しない | 忽略大小写 | 대소문자 무시
Original term | 原語 | 原术语 | 원어
Translation copied | 翻訳をコピーしました | 译文已复制 | 번역을 복사했습니다
No edits yet | 編集はまだありません | 尚无编辑 | 아직 편집 내용이 없습니다
Adds the control codes at the start and end of the original text (such as \C[6] or \!) to translations that lack them. Codes in the middle of a sentence are not placed; those rows keep the warning. | 原文の先頭と末尾にある制御文字 (\C[6] や \! など) が不足している翻訳に追加します。文中の制御文字は配置されないため、該当行には警告が残ります。 | 为缺少原文开头和结尾控制代码 (如 \C[6] 或 \!) 的译文补上这些代码。句子中间的代码不会被放置, 这些行仍会保留警告。 | 원문의 시작과 끝에 있는 제어 코드(\C[6], \! 등)가 없는 번역문에 이를 추가합니다. 문장 중간의 코드는 배치되지 않으며 해당 행에는 경고가 남습니다.
Saves the draft to the Output Folder (the same _draf file is overwritten) at the chosen interval, when the app goes to the background, and when you leave the editor. Needs an Output Folder. | 指定した間隔、アプリがバックグラウンドに移ったとき、エディタを離れるときに、ドラフトを出力フォルダに保存します (同じ _draf ファイルが上書きされます)。出力フォルダが必要です。 | 按所选间隔、应用转入后台时以及离开编辑器时, 将草稿保存到输出文件夹 (同一个 _draf 文件会被覆盖)。需要设置输出文件夹。 | 선택한 간격마다, 앱이 백그라운드로 전환될 때, 편집기를 나갈 때 초안을 출력 폴더에 저장합니다 (같은 _draf 파일을 덮어씁니다). 출력 폴더가 필요합니다.
{0} archives selected | {0} 個のアーカイブを選択中 | 已选择 {0} 个压缩包 | 아카이브 {0}개 선택됨
None of the selected files is an archive that can be extracted | 選択したファイルに、展開できるアーカイブはありません | 所选文件中没有可解包的压缩包 | 선택한 파일 중 풀 수 있는 아카이브가 없습니다
Replace | 置換 | 替换 | 바꾸기
Suggestions | 候補 | 建议 | 추천
✓ Matches this file's {0} | ✓ このファイルの{0}と一致します | ✓ 与此文件的{0}匹配 | ✓ 이 파일의 {0}와(과) 일치합니다
Continue with the next batch ({0} left) | 次のバッチに進む(残り{0}) | 继续处理下一批(剩余{0}) | 다음 배치 계속하기 ({0}개 남음)
Page {0} / {1} · {2} files | {0} / {1}ページ · {2}ファイル | 第 {0} / {1} 页 · {2} 个文件 | {0} / {1} 페이지 · 파일 {2}개
Scanning: {0} ({1}/{2}) | スキャン中: {0} ({1}/{2}) | 正在扫描: {0} ({1}/{2}) | 스캔 중: {0} ({1}/{2})
{0} · {1} files | {0} · {1}ファイル | {0} · {1} 个文件 | {0} · 파일 {1}개
Processing {0} of {1}: {2} | 処理中 {0}/{1}: {2} | 正在处理 {0}/{1}: {2} | 처리 중 {0}/{1}: {2}
{0} result files larger than their sources will be deleted (or the originals restored from _backup if the results replaced them). This cannot be undone. | 元ファイルより大きい結果ファイル{0}件が削除されます(結果で置き換えられている場合は_backupから元のファイルを復元します)。この操作は元に戻せません。 | 比源文件更大的 {0} 个结果文件将被删除(若结果已替换原文件,则从 _backup 还原原文件)。此操作无法撤销。 | 원본보다 큰 결과 파일 {0}개가 삭제됩니다(결과로 대체된 경우 _backup에서 원본을 복원합니다). 이 작업은 되돌릴 수 없습니다.
Result Files ({0}) | 結果ファイル({0}) | 结果文件({0}) | 결과 파일 ({0})
{0} file(s) checked · Incompatible: {1} · Warnings: {2} · Info: {3} | {0}ファイルをチェック · 非互換: {1} · 警告: {2} · 情報: {3} | 已检查 {0} 个文件 · 不兼容: {1} · 警告: {2} · 信息: {3} | 파일 {0}개 검사 · 비호환: {1} · 경고: {2} · 정보: {3}
{0} parts · {1}\n{2} … {3} | {0}パーツ · {1}\n{2} … {3} | {0} 个分卷 · {1}\n{2} … {3} | {0}개 파트 · {1}\n{2} … {3}
Done: {0} parts joined into {1} ({2}) in the output folder. | 完了: {0}個のパーツを結合して{1}({2})を出力フォルダーに作成しました。 | 完成: 已将 {0} 个分卷合并为 {1}({2}),保存在输出文件夹中。 | 완료: 파트 {0}개를 합쳐 {1}({2})을(를) 출력 폴더에 만들었습니다.
Restored: {0} files to their previous names. | 復元しました: {0}個のファイルを元の名前に戻しました。 | 已还原: {0} 个文件已恢复为原名称。 | 복원됨: 파일 {0}개를 이전 이름으로 되돌렸습니다.
checksum does NOT match on {0} | {0}のチェックサムが一致しません | {0} 的校验和不匹配 | {0}의 체크섬이 일치하지 않습니다
{0} files · {1} each | {0}ファイル · 各{1} | {0} 个文件 · 每个 {1} | 파일 {0}개 · 각 {1}
{0} files deleted, {1} could not be deleted. | {0}個のファイルを削除しました。{1}個は削除できませんでした。 | 已删除 {0} 个文件,{1} 个无法删除。 | 파일 {0}개를 삭제했고, {1}개는 삭제하지 못했습니다.
ASCII names with spaces/special marks: {0} | スペースや特殊記号を含むASCII名: {0} | 含空格/特殊符号的 ASCII 名称: {0} | 공백/특수 기호가 있는 ASCII 이름: {0}
{0} renamed files were not found in any text file (they may be loaded by scripts that build names, or simply unused). | 名前を変更した{0}個のファイルは、どのテキストファイルにも見つかりませんでした(名前を組み立てるスクリプトから読み込まれているか、単に未使用の可能性があります)。 | 在任何文本文件中都没有找到已重命名的 {0} 个文件(它们可能由拼接名称的脚本加载,或者只是未被使用)。 | 이름을 바꾼 파일 {0}개가 어떤 텍스트 파일에서도 발견되지 않았습니다(이름을 조합하는 스크립트에서 불러오거나 단순히 사용되지 않을 수 있습니다).
Editing references… ({0}/{1}) | 参照を編集中… ({0}/{1}) | 正在编辑引用… ({0}/{1}) | 참조 편집 중… ({0}/{1})
Restoring folder names… ({0}/{1}) | フォルダー名を復元中… ({0}/{1}) | 正在还原文件夹名称… ({0}/{1}) | 폴더 이름 복원 중… ({0}/{1})
Get {0} API Key | {0} APIキーを取得 | 获取 {0} API 密钥 | {0} API 키 받기
Connection OK. "Hello" → "{0}" | 接続OK。"Hello" → "{0}" | 连接正常。"Hello" → "{0}" | 연결 성공. "Hello" → "{0}"
Stopped: {0}. {1} row(s) already applied. | 停止しました: {0}。{1}行はすでに適用済みです。 | 已停止: {0}。已应用 {1} 行。 | 중지됨: {0}. {1}개 행은 이미 적용되었습니다.
Value "{0}" must be a number or true/false (skipped). | 値"{0}"は数値またはtrue/falseである必要があります(スキップしました)。 | 值"{0}"必须是数字或 true/false(已跳过)。 | 값 "{0}"은(는) 숫자 또는 true/false여야 합니다(건너뜀).
{0} text(s) exported to {1} in the output folder. | {0}件のテキストを出力フォルダーの{1}にエクスポートしました。 | 已将 {0} 条文本导出到输出文件夹中的 {1}。 | 텍스트 {0}개를 출력 폴더의 {1}(으)로 내보냈습니다.
View Warnings ({0}) | 警告を表示({0}) | 查看警告({0}) | 경고 보기 ({0})
Duplicate plugin name (positions {0} and {1}); the plugin header says it may be used more than once. | プラグイン名が重複しています(位置 {0} と {1})。プラグインのヘッダーには複数回使用できると記載されています。 | 插件名称重复(位置 {0} 和 {1});插件头部声明可以多次使用。 | 플러그인 이름이 중복됩니다(위치 {0}, {1}). 플러그인 헤더에 여러 번 사용할 수 있다고 되어 있습니다.
Needs base plugin "{0}" (@base) but it is disabled. | ベースプラグイン"{0}"(@base)が必要ですが、無効になっています。 | 需要基础插件"{0}"(@base),但它已被禁用。 | 기반 플러그인 "{0}"(@base)이(가) 필요하지만 비활성화되어 있습니다.
{0} problem(s) found | {0}件の問題が見つかりました | 发现 {0} 个问题 | 문제 {0}개 발견
Collect dialogue and choices from {0} into one CSV/TXT/JSON file | {0}のセリフと選択肢を1つのCSV/TXT/JSONファイルにまとめます | 将 {0} 中的对话和选项收集到一个 CSV/TXT/JSON 文件中 | {0}의 대사와 선택지를 하나의 CSV/TXT/JSON 파일로 모읍니다
{0}: {1} texts replaced | {0}: {1}件のテキストを置換しました | {0}: 已替换 {1} 条文本 | {0}: 텍스트 {1}개 교체됨
{0} files listed in {1} | {1}に{0}個のファイルが記載されています | {1} 中列出了 {0} 个文件 | {1}에 파일 {0}개가 나열되어 있습니다
{0} dialogue texts found | セリフのテキストが{0}件見つかりました | 找到 {0} 条对话文本 | 대사 텍스트 {0}개 발견
Searching covers ({0}/{1}): {2} | カバーを検索中 ({0}/{1}): {2} | 正在搜索封面 ({0}/{1}): {2} | 커버 검색 중 ({0}/{1}): {2}
App Settings | アプリ設定 | 应用设置 | 앱 설정
Input Folder (to be made into an archive) | 入力フォルダー(アーカイブ化するフォルダー) | 输入文件夹(将制作成压缩包) | 입력 폴더 (아카이브로 만들 폴더)
XOR key 0-255 (optional) | XORキー 0-255(任意) | XOR 密钥 0-255(可选) | XOR 키 0-255 (선택)
Theme mode | テーマモード | 主题模式 | 테마 모드
Indonesian | インドネシア語 | 印度尼西亚语 | 인도네시아어
Purple | パープル | 紫色 | 보라색
Detecting… | 検出中… | 正在检测… | 감지 중…
Cannot open the file | ファイルを開けません | 无法打开文件 | 파일을 열 수 없습니다
Error: {0} | エラー: {0} | 错误: {0} | 오류: {0}
Processing | 処理中 | 处理中 | 처리 중
Entire archive | アーカイブ全体 | 整个压缩包 | 아카이브 전체
XOR key | XORキー | XOR 密钥 | XOR 키
about {0} left | 残り約{0} | 约剩 {0} | 약 {0} 남음
Total size | 合計サイズ | 总大小 | 총 크기
No app can open this folder | このフォルダーを開けるアプリがありません | 没有可以打开此文件夹的应用 | 이 폴더를 열 수 있는 앱이 없습니다
Unsaved changes | 未保存の変更 | 未保存的更改 | 저장하지 않은 변경 사항
Language settings | 言語設定 | 语言设置 | 언어 설정
Remove default | デフォルトを解除 | 移除默认 | 기본값 해제
Choose language | 言語を選択 | 选择语言 | 언어 선택
Files checked | チェックしたファイル | 已检查的文件 | 검사한 파일
{0} of {1} match | {1}件中{0}件が一致 | {1} 项中有 {0} 项匹配 | {1}개 중 {0}개 일치
{0}: unreadable | {0}: 読み取れません | {0}: 无法读取 | {0}: 읽을 수 없음
This file cannot be shown as text | このファイルはテキストとして表示できません | 此文件无法以文本形式显示 | 이 파일은 텍스트로 표시할 수 없습니다
No files found | ファイルが見つかりません | 未找到文件 | 파일을 찾을 수 없습니다
Create a .{0} archive from a folder | フォルダーから.{0}アーカイブを作成 | 从文件夹创建 .{0} 压缩包 | 폴더에서 .{0} 아카이브 만들기
Decrypt/encrypt MV & MZ assets, unpack/pack XP, VX & VX Ace archives | MV・MZのアセットを復号/暗号化、XP・VX・VX Aceのアーカイブを展開/パック | 解密/加密 MV 和 MZ 资源,解包/打包 XP、VX 和 VX Ace 压缩包 | MV 및 MZ 에셋 복호화/암호화, XP, VX 및 VX Ace 아카이브 풀기/묶기
Decrypt Assets | アセットを復号 | 解密资源 | 에셋 복호화
Encrypt images and audio into .rpgmvp .rpgmvo .rpgmvm | 画像と音声を.rpgmvp .rpgmvo .rpgmvmに暗号化 | 将图片和音频加密为 .rpgmvp .rpgmvo .rpgmvm | 이미지와 오디오를 .rpgmvp .rpgmvo .rpgmvm으로 암호화
Import Save | セーブをインポート | 导入存档 | 세이브 가져오기
Value Editor | 値エディター | 数值编辑器 | 값 편집기
General | 一般 | 常规 | 일반
weapons | 武器 | 武器 | 무기
Variables | 変数 | 变量 | 변수
Pick the exported JSON (or the save file itself). Edit the values that appear below the Apply button, then press Apply. The result is written to the output folder with the same file name. | エクスポートしたJSON(またはセーブファイル本体)を選択します。適用ボタンの下に表示される値を編集し、適用を押してください。結果は同じファイル名で出力フォルダーに書き込まれます。 | 选择导出的 JSON(或存档文件本身)。编辑应用按钮下方显示的数值,然后点击应用。结果将以相同的文件名写入输出文件夹。 | 내보낸 JSON(또는 세이브 파일 자체)을 선택하세요. 적용 버튼 아래에 나타나는 값을 수정한 다음 적용을 누르세요. 결과는 같은 파일 이름으로 출력 폴더에 저장됩니다.
Key from System.json: {0} | System.jsonのキー: {0} | 来自 System.json 的密钥: {0} | System.json의 키: {0}
Decrypt | 復号 | 解密 | 복호화
Import | インポート | 导入 | 가져오기
RPGM MZ (zlib) | RPGM MZ (zlib) | RPGM MZ (zlib) | RPGM MZ (zlib)
Decryption finished | 復号が完了しました | 解密完成 | 복호화 완료
Values changed | 値を変更しました | 数值已更改 | 값이 변경되었습니다
No translatable text was found | 翻訳可能なテキストが見つかりませんでした | 未找到可翻译的文本 | 번역할 수 있는 텍스트를 찾지 못했습니다
Decrypting {0} files | {0}個のファイルを復号中 | 正在解密 {0} 个文件 | 파일 {0}개 복호화 중
Back up the original save (the original file gets a .bak extension) | 元のセーブをバックアップ(元のファイルに.bak拡張子が付きます) | 备份原存档(原文件将添加 .bak 扩展名) | 원본 세이브 백업 (원본 파일에 .bak 확장자가 붙습니다)
Names loaded: {0} | 読み込んだ名前: {0} | 已加载名称: {0} | 불러온 이름: {0}
Set {0} shown rows | 表示中の{0}行を設定 | 设置显示的 {0} 行 | 표시된 {0}개 행 설정
Items you don't own yet are listed with 0. Enter a number to add them. | 未所持のアイテムは0で表示されます。数値を入力すると追加できます。 | 尚未拥有的物品显示为 0。输入数字即可添加。 | 아직 가지고 있지 않은 아이템은 0으로 표시됩니다. 숫자를 입력하면 추가됩니다.
Empty / untranslated | 空 / 未翻訳 | 空 / 未翻译 | 비어 있음 / 미번역
Images: {0} · Audio: {1} · Other: {2} | 画像: {0} · 音声: {1} · その他: {2} | 图片: {0} · 音频: {1} · 其他: {2} | 이미지: {0} · 오디오: {1} · 기타: {2}
This image cannot be shown | この画像は表示できません | 无法显示此图片 | 이 이미지를 표시할 수 없습니다
Verification failed: the generated save could not be read back | 検証に失敗しました: 生成したセーブを読み戻せませんでした | 验证失败: 无法重新读取生成的存档 | 검증 실패: 생성된 세이브를 다시 읽을 수 없습니다
Pick the .txt/.csv/.json file from Export Text (RPG Maker or VN) (or a saved draft). Translation fields appear below the buttons. Save Draft keeps your work (file name gets _draf); Update Translation writes the finished file. | テキストのエクスポート(RPG MakerまたはVN)で作成した.txt/.csv/.jsonファイル(または保存した下書き)を選択します。翻訳欄はボタンの下に表示されます。下書き保存で作業内容を保存し(ファイル名に_drafが付きます)、翻訳を更新で完成したファイルを書き出します。 | 选择由导出文本(RPG Maker 或 VN)生成的 .txt/.csv/.json 文件(或已保存的草稿)。翻译栏位显示在按钮下方。保存草稿可保留你的工作(文件名会加上 _draf);更新翻译则写出完成的文件。 | 텍스트 내보내기(RPG Maker 또는 VN)에서 만든 .txt/.csv/.json 파일(또는 저장한 초안)을 선택하세요. 번역 입력란은 버튼 아래에 나타납니다. 초안 저장은 작업 내용을 보관하고(파일 이름에 _draf가 붙습니다), 번역 업데이트는 완성된 파일을 저장합니다.
Insert original text | 原文を挿入 | 插入原文 | 원문 삽입
File loaded: {0} entries | ファイルを読み込みました: {0}件 | 文件已加载: {0} 条 | 파일 불러옴: {0}개 항목
Translation Area | 翻訳エリア | 翻译区域 | 번역 영역
Uppercase | 大文字 | 大写 | 대문자
Replace words in translations | 翻訳内の単語を置換 | 替换译文中的词语 | 번역문의 단어 바꾸기
Whole words only | 単語全体のみ | 仅匹配整个单词 | 전체 단어만
No terms yet | 用語はまだありません | 暂无术语 | 아직 용어가 없습니다
Control codes differ from the original | 制御文字が原文と異なります | 控制代码与原文不同 | 제어 코드가 원문과 다릅니다
Clear History | 履歴を消去 | 清除历史记录 | 기록 지우기
Also fill empty fields (control codes only) | 空欄も埋める(制御文字のみ) | 同时填充空字段(仅控制代码) | 빈 입력란도 채우기 (제어 코드만)
On | オン | 开 | 켜짐
Archive {0}/{1}: {2} | アーカイブ {0}/{1}: {2} | 压缩包 {0}/{1}: {2} | 아카이브 {0}/{1}: {2}
Failed {0}: {1} | 失敗 {0}: {1} | 失败 {0}: {1} | 실패 {0}: {1}
{0} terms imported | {0}件の用語をインポートしました | 已导入 {0} 个术语 | 용어 {0}개를 가져왔습니다
Confirm exit: Editors | 終了の確認: エディター | 确认退出: 编辑器 | 종료 확인: 편집기
Checking {0}/{1}… | 確認中… {0}/{1} | 正在检查… {0}/{1} | 확인 중… {0}/{1}
Folder size: {0} | フォルダサイズ: {0} | 文件夹大小：{0} | 폴더 크기: {0}
Lines A: {0} · Lines B: {1} · same: {2} · added: {3} · removed: {4} | A の行数: {0} · B の行数: {1} · 同一: {2} · 追加: {3} · 削除: {4} | A 行数：{0} · B 行数：{1} · 相同：{2} · 新增：{3} · 删除：{4} | A 줄 수: {0} · B 줄 수: {1} · 동일: {2} · 추가: {3} · 삭제: {4}
{0} keys found · {1} files scanned | キー {0} 件を検出 · {1} ファイルをスキャン | 发现 {0} 个密钥 · 已扫描 {1} 个文件 | 키 {0}개 발견 · 파일 {1}개 검사
{0}: {1} files, {2} → ~{3} | {0}: {1} ファイル、{2} → 約{3} | {0}：{1} 个文件，{2} → 约 {3} | {0}: 파일 {1}개, {2} → 약 {3}
Converted: {0} · Unchanged: {1} · Skipped: {2} · Failed: {3} | 変換済み: {0} · 変更なし: {1} · スキップ: {2} · 失敗: {3} | 已转换：{0} · 未更改：{1} · 已跳过：{2} · 失败：{3} | 변환됨: {0} · 변경 없음: {1} · 건너뜀: {2} · 실패: {3}
Estimated result size: ~{0} from {1} ({2}) | 推定結果サイズ: 約{0}（元: {1}、{2}） | 预计结果大小：约 {0}（原始 {1}，{2}） | 예상 결과 크기: 약 {0} (원본 {1}, {2})
Built-in: {0} | 内蔵: {0} | 内置：{0} | 내장: {0}
Will make {0} parts ({1} each, last part {2}). | {0} 個のパーツを作成します（各 {1}、最後のパーツは {2}）。 | 将生成 {0} 个分卷（每个 {1}，最后一个为 {2}）。 | {0}개 파트를 만듭니다 (각 {1}, 마지막 파트 {2}).
"{0}" is not a numbered part (the name must end with .001, .002, …). | 「{0}」は番号付きパーツではありません（名前は .001、.002、… で終わる必要があります）。 | “{0}”不是带编号的分卷（名称必须以 .001、.002、… 结尾）。 | "{0}"은(는) 번호가 붙은 파트가 아닙니다 (이름은 .001, .002, …로 끝나야 합니다).
{0} files · {1} renamed · {2} unchanged · {3} with problems | {0} ファイル · {1} 名前変更 · {2} 変更なし · {3} 問題あり | {0} 个文件 · {1} 个已重命名 · {2} 个未更改 · {3} 个有问题 | 파일 {0}개 · 이름 변경 {1}개 · 변경 없음 {2}개 · 문제 {3}개
\nSHA-256 checksum saved as {0}.sha256. | \nSHA-256 チェックサムを {0}.sha256 として保存しました。 | \nSHA-256 校验和已保存为 {0}.sha256。 | \nSHA-256 체크섬을 {0}.sha256로 저장했습니다.
✗ {0} — {1} (the result may be corrupt) | ✗ {0} — {1}（結果が破損している可能性があります） | ✗ {0} — {1}（结果可能已损坏） | ✗ {0} — {1} (결과가 손상되었을 수 있습니다)
{0} files selected ({1}) | {0} ファイルを選択中（{1}） | 已选择 {0} 个文件（{1}） | 파일 {0}개 선택됨 ({1})
Offset {0} – {1} of {2} | オフセット {0} – {1} / {2} | 偏移量 {0} – {1} / {2} | 오프셋 {0} – {1} / {2}
Names too long (name > 100 or path > 200 characters): {0} | 名前が長すぎます（名前が100文字超、またはパスが200文字超）: {0} | 名称过长（名称超过 100 或路径超过 200 个字符）：{0} | 이름이 너무 깁니다 (이름 100자 초과 또는 경로 200자 초과): {0}
{0} text files skipped (not UTF-8 or too large). | テキストファイル {0} 件をスキップしました（UTF-8 以外、またはサイズ超過）。 | 已跳过 {0} 个文本文件（非 UTF-8 或过大）。 | 텍스트 파일 {0}개를 건너뛰었습니다 (UTF-8이 아니거나 너무 큼).
Renaming files… ({0}/{1}) | ファイル名を変更中… ({0}/{1}) | 正在重命名文件… ({0}/{1}) | 파일 이름 변경 중… ({0}/{1})
Done: {0} files and {1} folders renamed; {2} text files updated ({3} replacements). | 完了: ファイル {0} 件とフォルダ {1} 件の名前を変更、テキストファイル {2} 件を更新（{3} 件置換）。 | 完成：已重命名 {0} 个文件和 {1} 个文件夹；已更新 {2} 个文本文件（{3} 处替换）。 | 완료: 파일 {0}개와 폴더 {1}개 이름 변경, 텍스트 파일 {2}개 업데이트 ({3}건 치환).
{0} model(s) loaded. | {0} 個のモデルを読み込みました。 | 已加载 {0} 个模型。 | 모델 {0}개를 불러왔습니다.
Connection failed: {0} | 接続に失敗しました: {0} | 连接失败：{0} | 연결 실패: {0}
{0} plugin(s) scanned · {1} text(s) · {2} editable value(s) | プラグイン {0} 件をスキャン · テキスト {1} 件 · 編集可能な値 {2} 件 | 已扫描 {0} 个插件 · {1} 条文本 · {2} 个可编辑值 | 플러그인 {0}개 검사 · 텍스트 {1}개 · 편집 가능한 값 {2}개
{0} plugin(s) · {1} enabled | プラグイン {0} 件 · 有効 {1} 件 | {0} 个插件 · {1} 个已启用 | 플러그인 {0}개 · 활성 {1}개
{0} translation(s) filled into the editor fields. Review, then press Apply. | {0} 件の翻訳をエディタの欄に入力しました。確認してから「適用」を押してください。 | 已将 {0} 条翻译填入编辑器字段。请检查后点击“应用”。 | 번역 {0}개를 편집기 필드에 채웠습니다. 확인 후 '적용'을 누르세요.
{0} error(s) · {1} warning(s) · {2} info | エラー {0} 件 · 警告 {1} 件 · 情報 {2} 件 | {0} 个错误 · {1} 个警告 · {2} 条信息 | 오류 {0}개 · 경고 {1}개 · 정보 {2}개
Duplicate plugin name (positions {0} and {1}) with different parameters; likely intentional instances. | プラグイン名が重複しています（位置 {0} と {1}）。パラメータが異なるため、意図的なインスタンスの可能性があります。 | 插件名称重复（位置 {0} 和 {1}），参数不同；可能是有意创建的多个实例。 | 플러그인 이름이 중복됩니다 (위치 {0} 및 {1}). 매개변수가 달라 의도된 인스턴스일 수 있습니다.
"{0}" (@base) must load before this plugin; move it up. | 「{0}」(@base) はこのプラグインより先に読み込む必要があります。上に移動してください。 | “{0}”（@base）必须先于此插件加载；请将其上移。 | "{0}"(@base)은(는) 이 플러그인보다 먼저 로드되어야 합니다. 위로 이동하세요.
Missing from archive: {0} | アーカイブにありません: {0} | 压缩包中缺失：{0} | 아카이브에 없음: {0}
Put a CSV/TXT/JSON translation back into {0} | CSV/TXT/JSON の翻訳を {0} に書き戻します | 将 CSV/TXT/JSON 翻译写回 {0} | CSV/TXT/JSON 번역을 {0}에 다시 넣기
Decompiled: {0} | 逆コンパイル済み: {0} | 已反编译：{0} | 디컴파일됨: {0}
FuruArc is a free app independently developed by Fueeru.\n\nWe would like to thank all the developers and communities of the open-source projects that provided the libraries, tools and source code that support the development of this app. Information about the source and licence of each component can be found in the Source menu.\n\nCode that has been adapted or integrated remains subject to the licence terms of its original project. Please refer to each repository for further licence information.\n\nThis app is intended for personal use, such as translating and modifying games that you legally own. All trademarks, names and copyrights of games and third-party assets remain the property of their respective owners. | FuruArc は Fueeru が独自に開発した無料アプリです。\n\n本アプリの開発を支えてくださったライブラリ、ツール、ソースコードを提供してくださったすべてのオープンソースプロジェクトの開発者とコミュニティの皆さまに感謝いたします。各コンポーネントの出典とライセンスについては、Source メニューをご覧ください。\n\n改変または組み込みを行ったコードは、元のプロジェクトのライセンス条件に従います。詳しいライセンス情報は、各リポジトリをご確認ください。\n\n本アプリは、正規に所有しているゲームの翻訳や改造など、個人利用を目的としています。ゲームおよび第三者のアセットに関するすべての商標、名称、著作権は、それぞれの権利者に帰属します。 | FuruArc 是由 Fueeru 独立开发的免费应用。\n\n衷心感谢所有开源项目的开发者和社区，他们提供的库、工具和源代码为本应用的开发提供了支持。各组件的来源和许可证信息可在 Source 菜单中查看。\n\n经过改编或集成的代码仍受其原项目许可证条款的约束。更多许可证信息请参阅各代码仓库。\n\n本应用仅供个人使用，例如翻译和修改您合法拥有的游戏。游戏及第三方资源的所有商标、名称和版权均归其各自权利人所有。 | FuruArc는 Fueeru가 독자적으로 개발한 무료 앱입니다.\n\n이 앱의 개발을 뒷받침해 준 라이브러리, 도구, 소스 코드를 제공해 주신 모든 오픈소스 프로젝트의 개발자와 커뮤니티에 감사드립니다. 각 구성 요소의 출처와 라이선스 정보는 Source 메뉴에서 확인할 수 있습니다.\n\n수정하거나 통합한 코드는 원래 프로젝트의 라이선스 조건을 따릅니다. 자세한 라이선스 정보는 각 저장소를 참고하세요.\n\n이 앱은 본인이 합법적으로 소유한 게임의 번역 및 수정 같은 개인 용도로 만들어졌습니다. 게임 및 제3자 에셋의 모든 상표, 이름, 저작권은 각 권리자에게 귀속됩니다.
Could not read: {0} | 読み取れませんでした: {0} | 无法读取：{0} | 읽을 수 없음: {0}
Covers found: {0} of {1} games | カバー検出: {1} 本中 {0} 本 | 已找到封面：{0} / {1} 个游戏 | 표지 발견: 게임 {1}개 중 {0}개
Theme, color, language and system | テーマ、色、言語、システム | 主题、颜色、语言和系统 | 테마, 색상, 언어 및 시스템
Output Directory | 出力フォルダ | 输出目录 | 출력 폴더
XOR key 0-255 (empty = auto) | XOR キー 0-255（空欄 = 自動） | XOR 密钥 0-255（留空 = 自动） | XOR 키 0-255 (비워 두면 자동)
Dark | ダーク | 深色 | 다크
Blue | ブルー | 蓝色 | 블루
Pink | ピンク | 粉色 | 핑크
Unrecognized | 認識できません | 无法识别 | 인식할 수 없음
Invalid folder | 無効なフォルダ | 无效的文件夹 | 잘못된 폴더
Done: {0} succeeded, {1} failed ({2} s) | 完了: 成功 {0} 件、失敗 {1} 件（{2} 秒） | 完成：成功 {0} 个，失败 {1} 个（{2} 秒） | 완료: 성공 {0}개, 실패 {1}개 ({2}초)
Cancel process? | 処理をキャンセルしますか? | 要取消处理吗？ | 작업을 취소할까요?
Partial | 一部 | 部分 | 부분
0x%02X (auto-detected) | 0x%02X（自動検出） | 0x%02X（自动检测） | 0x%02X (자동 감지)
Extraction finished | 展開が完了しました | 解压完成 | 추출 완료
Time | 時間 | 时间 | 시간
Ignore when creating archives (comma separated, * allowed) | アーカイブ作成時に除外（カンマ区切り、* 使用可） | 创建压缩包时忽略（逗号分隔，可用 *） | 아카이브 생성 시 제외 (쉼표로 구분, * 사용 가능)
Settings have not been saved, are you sure you want to leave? | 設定が保存されていません。このまま離れますか? | 设置尚未保存，确定要离开吗？ | 설정이 저장되지 않았습니다. 정말 나가시겠어요?
System settings | システム設定 | 系统设置 | 시스템 설정
Background processing | バックグラウンド処理 | 后台处理 | 백그라운드 처리
Open with | アプリで開く | 打开方式 | 다른 앱으로 열기
Size matches | サイズ一致 | 大小匹配 | 크기 일치
Not available for this format | この形式では利用できません | 此格式不可用 | 이 형식에서는 사용할 수 없습니다
{0}: size {1}, expected {2} | {0}: サイズ {1}、期待値 {2} | {0}：大小 {1}，预期 {2} | {0}: 크기 {1}, 예상 {2}
Search files or folders… | ファイルまたはフォルダを検索… | 搜索文件或文件夹… | 파일 또는 폴더 검색…
Tap the name of an image, audio or text file to preview it; use the checkbox to select | 画像・音声・テキストファイルの名前をタップするとプレビューできます。選択にはチェックボックスを使います | 点按图片、音频或文本文件的名称即可预览；使用复选框进行选择 | 이미지, 오디오, 텍스트 파일의 이름을 탭하면 미리 볼 수 있습니다. 선택하려면 체크박스를 사용하세요
Wrong file: this is not a {0} archive | ファイルが違います: {0} アーカイブではありません | 文件错误：这不是 {0} 压缩包 | 잘못된 파일: {0} 아카이브가 아닙니다
Data Translation | データ翻訳 | 数据翻译 | 데이터 번역
Encrypt Assets | アセットを暗号化 | 加密资源 | 에셋 암호화
Collect dialog and names from data/*.json into one file | data/*.json からセリフと名前を 1 つのファイルにまとめます | 将 data/*.json 中的对话和名称汇总到一个文件 | data/*.json의 대사와 이름을 하나의 파일로 모읍니다
Turn the edited JSON back into a save file | 編集した JSON をセーブファイルに戻します | 将编辑后的 JSON 转换回存档文件 | 편집한 JSON을 세이브 파일로 되돌립니다
Edit gold, characters, items, variables and switches of a save | セーブデータの所持金、キャラクター、アイテム、変数、スイッチを編集します | 编辑存档中的金币、角色、物品、变量和开关 | 세이브의 골드, 캐릭터, 아이템, 변수, 스위치를 편집합니다
chars | 文字 | 字符 | 글자
Weapons | 武器 | 武器 | 무기
Switches | スイッチ | 开关 | 스위치
Upload System.json (Optional) | System.json をアップロード（任意） | 上传 System.json（可选） | System.json 업로드 (선택)
Key detected from an image: {0} | 画像からキーを検出しました: {0} | 已从图片中检测到密钥：{0} | 이미지에서 키 감지됨: {0}
Encrypt | 暗号化 | 加密 | 암호화
Result: terjemahan.csv, .txt or .json in the output folder. | 結果: 出力フォルダに terjemahan.csv、.txt、または .json が作成されます。 | 结果：输出目录中会生成 terjemahan.csv、.txt 或 .json。 | 결과: 출력 폴더에 terjemahan.csv, .txt 또는 .json이 생성됩니다.
RPGM MV (LZString) | RPGM MV (LZString) | RPGM MV (LZString) | RPGM MV (LZString)
Encryption finished | 暗号化が完了しました | 加密完成 | 암호화 완료
No matching asset files found in this folder | このフォルダに該当するアセットファイルが見つかりません | 此文件夹中未找到匹配的资源文件 | 이 폴더에서 일치하는 에셋 파일을 찾을 수 없습니다
The translation file has no translations to apply | 翻訳ファイルに適用できる翻訳がありません | 翻译文件中没有可应用的翻译 | 번역 파일에 적용할 번역이 없습니다
System.json updated (key and encrypted flags) | System.json を更新しました（キーと暗号化フラグ） | System.json 已更新（密钥和加密标志） | System.json이 업데이트되었습니다 (키 및 암호화 플래그)
Backup created: {0} | バックアップを作成しました: {0} | 已创建备份：{0} | 백업을 만들었습니다: {0}
No database files (System, Items, Weapons, Armors, Actors) were found in this folder | このフォルダにデータベースファイル（System、Items、Weapons、Armors、Actors）が見つかりません | 此文件夹中未找到数据库文件（System、Items、Weapons、Armors、Actors） | 이 폴더에서 데이터베이스 파일(System, Items, Weapons, Armors, Actors)을 찾을 수 없습니다
All ON (shown) | すべて ON（表示中） | 全部开启（当前显示） | 모두 ON (표시 중)
No rows to change | 変更する行がありません | 没有要更改的行 | 변경할 행이 없습니다
Control code warnings | 制御文字の警告 | 控制码警告 | 제어 코드 경고
Preview image | プレビュー画像 | 预览图片 | 미리보기 이미지
The JSON must be an object ({ … }) like an RPG Maker save | JSON は RPG Maker のセーブのようにオブジェクト（{ … }）である必要があります | JSON 必须是对象（{ … }），就像 RPG Maker 存档一样 | JSON은 RPG Maker 세이브처럼 객체({ … })여야 합니다
Upload a System.json file to get the encryption key automatically | System.json ファイルをアップロードすると、暗号化キーを自動取得します | 上传 System.json 文件即可自动获取加密密钥 | System.json 파일을 업로드하면 암호화 키를 자동으로 가져옵니다
Save Draft | 下書きを保存 | 保存草稿 | 임시 저장
Original text copied | 元のテキストをコピーしました | 已复制原文 | 원문을 복사했습니다
Translation file written | 翻訳ファイルを書き出しました | 翻译文件已写入 | 번역 파일을 작성했습니다
Save Data Editing | セーブデータ編集 | 存档数据编辑 | 세이브 데이터 편집
Lowercase | 小文字 | 小写 | 소문자
{0} texts changed | {0} 件のテキストを変更 | 已更改 {0} 条文本 | 텍스트 {0}개 변경됨
Matches: {0} in {1} texts | 一致: {1} 件のテキスト中 {0} 件 | 匹配：{1} 条文本中 {0} 处 | 일치: 텍스트 {1}개 중 {0}건
Fill identical entries | 同一エントリを一括入力 | 填充相同条目 | 동일 항목 채우기
Edit History | 編集履歴 | 编辑历史 | 편집 기록
Showing the latest {0} of {1} edits. Tap an entry to open it. | 最新 {0} 件を表示中（全 {1} 件）。項目をタップすると開きます。 | 显示最近 {0} 条，共 {1} 条编辑。点按条目即可打开。 | 전체 {1}개 중 최근 {0}개 편집을 표시 중입니다. 항목을 탭하면 열립니다.
Native text input | ネイティブテキスト入力 | 原生文本输入 | 네이티브 텍스트 입력
{0} min | {0} 分 | {0} 分钟 | {0}분
{0} ({1} skipped) | {0}（{1} 件スキップ） | {0}（跳过 {1} 个） | {0} ({1}개 건너뜀)
Import / export glossary (CSV) | 用語集のインポート/エクスポート（CSV） | 导入/导出术语表（CSV） | 용어집 가져오기/내보내기 (CSV)
{0} terms exported | {0} 件の用語をエクスポートしました | 已导出 {0} 个术语 | 용어 {0}개를 내보냈습니다
Ask before leaving any editor (Translation Editor, Save Editor, Plugin Scanner, Plugin.js Editor) when there are unsaved changes | 未保存の変更があるとき、エディタ（翻訳エディタ、セーブエディタ、プラグインスキャナ、Plugin.js エディタ）を閉じる前に確認します | 当有未保存的更改时，离开任何编辑器（翻译编辑器、存档编辑器、插件扫描器、Plugin.js 编辑器）前先询问 | 저장하지 않은 변경 사항이 있을 때 편집기(번역 편집기, 세이브 편집기, 플러그인 스캐너, Plugin.js 편집기)를 나가기 전에 확인합니다
{0} files checked · {1} healthy · {2} warnings · {3} problems | {0}個のファイルを確認 · 正常 {1} · 警告 {2} · 問題 {3} | 已检查 {0} 个文件 · 正常 {1} · 警告 {2} · 问题 {3} | 파일 {0}개 확인 · 정상 {1} · 경고 {2} · 문제 {3}
{0} files in {1} folders | {1}個のフォルダに{0}個のファイル | {1} 个文件夹中共 {0} 个文件 | 폴더 {1}개에 파일 {0}개
Entries A/B: {0} / {1} · Filled A/B: {2} / {3} | エントリ A/B: {0} / {1} · 入力済み A/B: {2} / {3} | 条目 A/B：{0} / {1} · 已填写 A/B：{2} / {3} | 항목 A/B: {0} / {1} · 입력됨 A/B: {2} / {3}
Encrypted files ({0}) | 暗号化されたファイル ({0}) | 已加密文件 ({0}) | 암호화된 파일 ({0})
{0} file(s) selected · {1} | {0}個のファイルを選択中 · {1} | 已选择 {0} 个文件 · {1} | 파일 {0}개 선택됨 · {1}
Size: {0} → {1} | サイズ: {0} → {1} | 大小：{0} → {1} | 크기: {0} → {1}
{0}% · about {1} left | {0}% · 残り約{1} | {0}% · 约剩 {1} | {0}% · 약 {1} 남음
Sample: {0} | サンプル: {0} | 示例：{0} | 샘플: {0}
"""

    const val T4 = """
Too many parts (maximum {0}). Increase the part size. | パーツが多すぎます (最大 {0})。パーツサイズを大きくしてください。 | 分块过多（最多 {0} 个）。请增大分块大小。 | 파트가 너무 많습니다 (최대 {0}개). 파트 크기를 늘려 주세요.
"{0}" belongs to a different file. Pick parts of one file only. | 「{0}」は別のファイルに属しています。1つのファイルのパーツのみを選んでください。 | “{0}”属于另一个文件。请只选择同一个文件的分块。 | "{0}"은(는) 다른 파일의 파트입니다. 한 파일의 파트만 선택해 주세요.
Rename {0} files? | {0}個のファイルの名前を変更しますか? | 要重命名 {0} 个文件吗？ | 파일 {0}개의 이름을 바꿀까요?
{0} parts · {1} | {0}パーツ · {1} | {0} 个分块 · {1} | 파트 {0}개 · {1}
✗ {0} — failed: {1} | ✗ {0} — 失敗: {1} | ✗ {0} — 失败：{1} | ✗ {0} — 실패: {1}
Delete {0} selected files | 選択した{0}個のファイルを削除 | 删除所选的 {0} 个文件 | 선택한 파일 {0}개 삭제
Found at offset {0} (shown on the first row). | オフセット {0} で見つかりました (先頭行に表示)。 | 在偏移 {0} 处找到（显示在第一行）。 | 오프셋 {0}에서 찾았습니다 (첫 번째 행에 표시).
Names that differ only in letter case (clash on Windows/Android): {0} | 大文字小文字のみが異なる名前 (Windows/Androidで衝突): {0} | 仅大小写不同的名称（在 Windows/Android 上会冲突）：{0} | 대소문자만 다른 이름 (Windows/Android에서 충돌): {0}
Page {0} / {1} · {2} names | ページ {0} / {1} · {2}件の名前 | 第 {0} / {1} 页 · {2} 个名称 | 페이지 {0} / {1} · 이름 {2}개
Renaming folders… ({0}/{1}) | フォルダ名を変更中… ({0}/{1}) | 正在重命名文件夹…（{0}/{1}） | 폴더 이름 변경 중… ({0}/{1})
{0} original text files backed up to {1}. | 元のテキストファイル{0}個を{1}にバックアップしました。 | 已将 {0} 个原始文本文件备份到 {1}。 | 원본 텍스트 파일 {0}개를 {1}에 백업했습니다.
Could not load models: {0} | モデルを読み込めませんでした: {0} | 无法加载模型：{0} | 모델을 불러오지 못했습니다: {0}
Cache: {0} entries | キャッシュ: {0}件 | 缓存：{0} 条 | 캐시: {0}개 항목
{0} parameter(s) · {1} text(s) · {2} value(s) | パラメータ {0} · テキスト {1} · 値 {2} | {0} 个参数 · {1} 条文本 · {2} 个值 | 매개변수 {0}개 · 텍스트 {1}개 · 값 {2}개
Ready to add: {0} | 追加可能: {0} | 可添加：{0} | 추가 가능: {0}
Plugin "{0}" is removed from the list (its plugin file is not deleted). | プラグイン「{0}」を一覧から削除します (プラグインファイル自体は削除されません)。 | 插件“{0}”将从列表中移除（不会删除其插件文件）。 | 플러그인 "{0}"을(를) 목록에서 제거합니다 (플러그인 파일은 삭제되지 않습니다).
{0} difference(s) | {0}件の差異 | {0} 处差异 | 차이 {0}개
{0} files are in the plugin folder but not registered in plugins.js (tap to see the list). | {0}個のファイルがプラグインフォルダにありますが plugins.js に登録されていません (タップで一覧表示)。 | 插件文件夹中有 {0} 个文件未在 plugins.js 中注册（点按查看列表）。 | 플러그인 폴더에 있지만 plugins.js에 등록되지 않은 파일이 {0}개 있습니다 (탭하면 목록 표시).
Should load after "{0}" (@orderAfter) but the order is reversed. | 「{0}」(@orderAfter) の後に読み込まれるべきですが、順序が逆になっています。 | 应在“{0}”(@orderAfter) 之后加载，但顺序颠倒了。 | "{0}"(@orderAfter) 뒤에 로드되어야 하지만 순서가 반대입니다.
In the archive but not in the source folder: {0} | アーカイブにはありますが、ソースフォルダにはありません: {0} | 在压缩包中但不在源文件夹中：{0} | 아카이브에는 있지만 소스 폴더에는 없음: {0}
Found {0} files ({1}) | {0}個のファイルが見つかりました ({1}) | 找到 {0} 个文件（{1}） | 파일 {0}개를 찾았습니다 ({1})
{0} files could not be decompiled (see log) | {0}個のファイルを逆コンパイルできませんでした (ログを参照) | {0} 个文件无法反编译（见日志） | 파일 {0}개를 디컴파일하지 못했습니다 (로그 참조)
Only the "{0}" entry in the Game Assets list is removed. The real folder and its files in storage are NOT deleted. | ゲームアセット一覧から「{0}」の項目のみが削除されます。ストレージ内の実際のフォルダとファイルは削除されません。 | 仅会从游戏资源列表中移除“{0}”条目。存储空间中的实际文件夹及其文件不会被删除。 | 게임 에셋 목록에서 "{0}" 항목만 제거됩니다. 저장소의 실제 폴더와 파일은 삭제되지 않습니다.
Using {0}. Holds temporary files for previews; safe to delete. | {0} を使用中。プレビュー用の一時ファイルを保持します。削除しても問題ありません。 | 正在使用 {0}。用于存放预览的临时文件，可以安全删除。 | {0}을(를) 사용 중입니다. 미리보기용 임시 파일을 보관하며, 삭제해도 안전합니다.
{0} / {1} files | {0} / {1} 個のファイル | {0} / {1} 个文件 | 파일 {0} / {1}개
Back | 戻る | 返回 | 뒤로
Output filename | 出力ファイル名 | 输出文件名 | 출력 파일 이름
Compress (zlib) | 圧縮 (zlib) | 压缩 (zlib) | 압축 (zlib)
Theme color | テーマカラー | 主题颜色 | 테마 색상
Light blue | ライトブルー | 浅蓝色 | 하늘색
Orange | オレンジ | 橙色 | 주황색
Unrecognized format (check magic bytes) | 認識できない形式です (マジックバイトを確認してください) | 无法识别的格式（请检查魔数） | 인식할 수 없는 형식입니다 (매직 바이트를 확인하세요)
Failed to write the output file | 出力ファイルの書き込みに失敗しました | 写入输出文件失败 | 출력 파일을 쓰지 못했습니다
{0} files will be packed into {1} | {0}個のファイルを{1}にパックします | 将把 {0} 个文件打包到 {1} | 파일 {0}개를 {1}(으)로 묶습니다
A process is running. Are you sure you want to cancel? | 処理を実行中です。キャンセルしますか? | 有任务正在运行。确定要取消吗？ | 작업이 실행 중입니다. 취소하시겠습니까?
{0} files and {1} folders selected | {0}個のファイルと{1}個のフォルダを選択中 | 已选择 {0} 个文件和 {1} 个文件夹 | 파일 {0}개와 폴더 {1}개 선택됨
None (not encrypted) | なし (暗号化なし) | 无（未加密） | 없음 (암호화 안 됨)
Archive created | アーカイブを作成しました | 压缩包已创建 | 아카이브를 만들었습니다
Open folder | フォルダを開く | 打开文件夹 | 폴더 열기
{0} files · {1} (before compression) | {0}個のファイル · {1} (圧縮前) | {0} 个文件 · {1}（压缩前） | 파일 {0}개 · {1} (압축 전)
Yes, leave | はい、離れる | 是，离开 | 예, 나갑니다
If the file already exists when exporting | エクスポート時にファイルが既に存在する場合 | 导出时如果文件已存在 | 내보낼 때 파일이 이미 있는 경우
Keeps running when the app is closed or the screen is off, and shows a notification | アプリを閉じたり画面を消したりしても実行を続け、通知を表示します | 关闭应用或熄屏后仍会继续运行，并显示通知 | 앱을 닫거나 화면이 꺼져도 계속 실행되며 알림을 표시합니다
Check extracted files | 展開したファイルを確認 | 检查已解包的文件 | 푼 파일 확인
Unreadable | 読み取れません | 无法读取 | 읽을 수 없음
All files look intact | すべてのファイルは問題ありません | 所有文件看起来都完好 | 모든 파일이 온전해 보입니다
{0}: checksum mismatch | {0}: チェックサムが一致しません | {0}：校验和不匹配 | {0}: 체크섬이 일치하지 않습니다
{0} results | {0}件の結果 | {0} 条结果 | 결과 {0}개
VN Tools | VN Tools | VN Tools | VN Tools
Wrong file: detected {0}, not {1} | ファイルが違います: {1} ではなく {0} が検出されました | 文件不正确：检测到 {0}，而不是 {1} | 잘못된 파일: {1}이(가) 아니라 {0}이(가) 감지되었습니다
Export game text to a file for translation, then import it back | ゲームのテキストを翻訳用にファイルへ書き出し、後で取り込みます | 将游戏文本导出为文件以便翻译，之后再导入回去 | 번역을 위해 게임 텍스트를 파일로 내보낸 뒤 다시 가져옵니다
Turn .png_ .ogg_ .m4a_ files back into normal files | .png_ .ogg_ .m4a_ ファイルを通常のファイルに戻します | 将 .png_ .ogg_ .m4a_ 文件还原为普通文件 | .png_ .ogg_ .m4a_ 파일을 일반 파일로 되돌립니다
Write the translated text back into data/*.json | 翻訳したテキストを data/*.json に書き戻します | 将翻译后的文本写回 data/*.json | 번역한 텍스트를 data/*.json에 다시 씁니다
Data folder | データフォルダ | 数据文件夹 | 데이터 폴더
Save File / JSON | セーブファイル / JSON | 存档文件 / JSON | 저장 파일 / JSON
Characters | キャラクター | 角色 | 캐릭터
armors | armors | armors | armors
No editable values were found in this file | このファイルには編集可能な値が見つかりませんでした | 此文件中未找到可编辑的值 | 이 파일에서 편집할 수 있는 값을 찾지 못했습니다
This is not a System.json file | System.json ファイルではありません | 这不是 System.json 文件 | System.json 파일이 아닙니다
No key found yet | キーはまだ見つかっていません | 尚未找到密钥 | 아직 키를 찾지 못했습니다
Only images in img/ and audio in audio/ are encrypted. System.json in the output folder is updated with the key. | img/ の画像と audio/ の音声のみが暗号化されます。出力フォルダの System.json にキーが反映されます。 | 仅加密 img/ 中的图片和 audio/ 中的音频。输出文件夹中的 System.json 会更新为新密钥。 | img/의 이미지와 audio/의 오디오만 암호화됩니다. 출력 폴더의 System.json에 키가 반영됩니다.
Choose the same data folder you exported from. Translated files go to the output folder (choose the data folder itself to overwrite). | エクスポート元と同じデータフォルダを選んでください。翻訳済みファイルは出力フォルダに保存されます (上書きする場合はデータフォルダ自体を選択)。 | 请选择导出时使用的同一个数据文件夹。翻译后的文件会保存到输出文件夹（选择数据文件夹本身则会覆盖原文件）。 | 내보낼 때 사용한 것과 같은 데이터 폴더를 선택하세요. 번역된 파일은 출력 폴더에 저장됩니다 (덮어쓰려면 데이터 폴더 자체를 선택).
Save format to create | 作成するセーブ形式 | 要创建的存档格式 | 만들 저장 형식
Save exported | セーブをエクスポートしました | 存档已导出 | 저장 파일을 내보냈습니다
The key must be exactly 32 hex characters (0-9, a-f) | キーは正確に32桁の16進数 (0-9, a-f) である必要があります | 密钥必须恰好为 32 个十六进制字符 (0-9, a-f) | 키는 정확히 32자리 16진수 문자(0-9, a-f)여야 합니다
No translation matched the game files. Check that this is the same folder that was exported | ゲームファイルに一致する翻訳がありませんでした。エクスポートしたときと同じフォルダか確認してください | 没有翻译与游戏文件匹配。请检查是否为导出时使用的同一个文件夹 | 게임 파일과 일치하는 번역이 없습니다. 내보낸 것과 같은 폴더인지 확인하세요
{0} texts written to {1} | {0}件のテキストを{1}に書き込みました | 已将 {0} 条文本写入 {1} | 텍스트 {0}개를 {1}에 썼습니다
No existing save to back up | バックアップする既存のセーブがありません | 没有可备份的现有存档 | 백업할 기존 저장 파일이 없습니다
Search name, ID or value | 名前、ID、値で検索 | 搜索名称、ID 或值 | 이름, ID 또는 값 검색
All OFF (shown) | すべてOFF (表示中) | 全部关闭（当前显示的） | 모두 끄기 (표시된 항목)
Entries in file | ファイル内のエントリ | 文件中的条目 | 파일 내 항목
Control codes differ: {0} | 制御文字が異なります: {0} | 控制码不一致：{0} | 제어 코드가 다릅니다: {0}
Next image | 次の画像 | 下一张图片 | 다음 이미지
This does not look like an RPG Maker save (no party, actors, variables or switches) | RPG Maker のセーブデータではないようです (パーティ、アクター、変数、スイッチがありません) | 这似乎不是 RPG Maker 存档（没有队伍、角色、变量或开关） | RPG Maker 저장 파일이 아닌 것 같습니다 (파티, 액터, 변수, 스위치가 없음)
Translation Editor | 翻訳エディター | 翻译编辑器 | 번역 편집기
Update Translation | 翻訳を更新 | 更新翻译 | 번역 업데이트
No translatable entries were found in this file | このファイルには翻訳可能なエントリが見つかりませんでした | 此文件中未找到可翻译的条目 | 이 파일에서 번역할 수 있는 항목을 찾지 못했습니다
Entries written | 書き込んだエントリ | 已写入的条目 | 쓴 항목
Filled {0} of {1} - {2}% / 100% | {1}個中{0}個入力済み - {2}% / 100% | 已填写 {0} / {1} - {2}% / 100% | {1}개 중 {0}개 입력됨 - {2}% / 100%
Auto wrap translations | 翻訳を自動改行 | 自动换行翻译 | 번역 자동 줄바꿈
Undo last bulk change | 直前の一括変更を元に戻す | 撤销上一次批量更改 | 마지막 일괄 변경 되돌리기
Glossary | 用語集 | 术语表 | 용어집
Empty entries whose original text is exactly the same as a translated entry get the same translation. | 原文がまったく同じ翻訳済みエントリがある場合、未入力のエントリに同じ翻訳を設定します。 | 原文与某个已翻译条目完全相同的空条目，将采用相同的翻译。 | 원문이 번역된 항목과 완전히 같은 빈 항목에는 같은 번역이 적용됩니다.
New | 新規 | 新建 | 새로 만들기
{0} edits. Tap an entry to open it. | {0}件の編集。エントリをタップして開きます。 | {0} 处编辑。点按条目即可打开。 | {0}개 편집됨. 항목을 탭하면 열립니다.
Use Android's built-in text fields to avoid bugs instead of the app's own text fields | アプリ独自のテキストフィールドではなく Android 標準のテキストフィールドを使用して不具合を避ける | 使用 Android 内置文本框而非应用自带文本框，以避免出现问题 | 앱 자체 텍스트 필드 대신 Android 기본 텍스트 필드를 사용하여 버그를 방지합니다
Auto-saved {0} | {0} を自動保存しました | 已自动保存 {0} | {0} 자동 저장됨
Archives | アーカイブ | 压缩包 | 아카이브
Simple CSV with two columns: original term, translation. | 2列のシンプルなCSV: 原語、訳語。 | 两列的简单 CSV：原词、译词。 | 두 열로 된 간단한 CSV: 원어, 번역어.
No terms to use | 使用する用語がありません | 没有可用的术语 | 사용할 용어가 없습니다
There are unsaved changes. Leave anyway? | 未保存の変更があります。このまま離れますか? | 有未保存的更改。仍要离开吗？ | 저장하지 않은 변경 사항이 있습니다. 그래도 나가시겠습니까?
{0} plain image/audio/video files skipped | 通常の画像/音声/動画ファイル {0} 件をスキップしました | 已跳过 {0} 个普通图片/音频/视频文件 | 일반 이미지/오디오/비디오 파일 {0}개를 건너뛰었습니다
{0} empty files (0 bytes) | 空のファイル {0} 件 (0 バイト) | {0} 个空文件（0 字节） | 빈 파일 {0}개 (0바이트)
Done: {0} ({1}) saved in the output folder. | 完了: {0} ({1}) を出力フォルダに保存しました。 | 完成：{0}（{1}）已保存到输出文件夹。 | 완료: {0}({1})을(를) 출력 폴더에 저장했습니다.
Page {0} / {1} | ページ {0} / {1} | 第 {0} / {1} 页 | {0} / {1} 페이지
{0} file(s) selected · {1} · {2} | {0} 個のファイルを選択 · {1} · {2} | 已选择 {0} 个文件 · {1} · {2} | 파일 {0}개 선택됨 · {1} · {2}
… and {0} more | …ほか {0} 件 | …还有 {0} 项 | …외 {0}개
Source: {0}\nResult: {1}\nChange: {2} | 元: {0}\n結果: {1}\n変更: {2} | 来源：{0}\n结果：{1}\n更改：{2} | 원본: {0}\n결과: {1}\n변경: {2}
Could not create a sample: {0} | サンプルを作成できませんでした: {0} | 无法创建示例：{0} | 샘플을 만들 수 없습니다: {0}
Done: the {0} file was split into {1} parts ({2}.001 etc.) in the output folder. | 完了: {0} ファイルを {1} 個に分割し、出力フォルダに保存しました ({2}.001 など)。 | 完成：{0} 文件已拆分为 {1} 个部分（{2}.001 等），保存在输出文件夹中。 | 완료: {0} 파일을 {1}개로 분할하여 출력 폴더에 저장했습니다 ({2}.001 등).
Part number {0} was selected more than once. | パート番号 {0} が複数回選択されています。 | 分卷编号 {0} 被重复选择。 | 파트 번호 {0}이(가) 여러 번 선택되었습니다.
Done: {0} files renamed. | 完了: {0} 個のファイルの名前を変更しました。 | 完成：已重命名 {0} 个文件。 | 완료: 파일 {0}개의 이름을 변경했습니다.
Checksum found: {0} | チェックサムが見つかりました: {0} | 找到校验和：{0} | 체크섬을 찾았습니다: {0}
Checking file contents… {0}/{1} | ファイルの内容を確認中… {0}/{1} | 正在检查文件内容… {0}/{1} | 파일 내용 확인 중… {0}/{1}
Delete {0} files? | {0} 個のファイルを削除しますか？ | 删除 {0} 个文件？ | 파일 {0}개를 삭제할까요?
Folder contents: {0} files, {1} folders | フォルダの内容: ファイル {0} 個、フォルダ {1} 個 | 文件夹内容：{0} 个文件，{1} 个文件夹 | 폴더 내용: 파일 {0}개, 폴더 {1}개
Formats often unsupported by Android WebView: {0} | Android WebView で非対応のことが多い形式: {0} | Android WebView 通常不支持的格式：{0} | Android WebView에서 지원되지 않는 경우가 많은 형식: {0}
Rename {0} items? | {0} 個の項目の名前を変更しますか？ | 重命名 {0} 个项目？ | 항목 {0}개의 이름을 변경할까요?
Restoring references… ({0}/{1}) | 参照を復元中… ({0}/{1}) | 正在还原引用… ({0}/{1}) | 참조 복원 중… ({0}/{1})
{0} items failed. | {0} 件が失敗しました。 | {0} 项失败。 | {0}개 항목이 실패했습니다.
{0} rows · ~{1} characters · {2} request(s) | {0} 行 · 約 {1} 文字 · {2} リクエスト | {0} 行 · 约 {1} 个字符 · {2} 次请求 | {0}행 · 약 {1}자 · 요청 {2}회
Retry failed ({0}) | 失敗した項目を再試行 ({0}) | 重试失败项 ({0}) | 실패 항목 재시도 ({0})
Page {0} of {1} · {2} item(s) | {1} ページ中 {0} ページ目 · {2} 件 | 第 {0} 页，共 {1} 页 · {2} 项 | {1}페이지 중 {0}페이지 · {2}개 항목
Plugin "{0}" added to the list (at the bottom). | プラグイン「{0}」をリストに追加しました (末尾)。 | 插件“{0}”已添加到列表（末尾）。 | 플러그인 "{0}"을(를) 목록 맨 아래에 추가했습니다.
Profile "{0}" saved ({1} plugin(s)). | プロファイル「{0}」を保存しました (プラグイン {1} 個)。 | 配置文件“{0}”已保存（{1} 个插件）。 | 프로필 "{0}"을(를) 저장했습니다 (플러그인 {1}개).
Duplicate plugin name with identical parameters (positions {0} and {1}); probably unnecessary. | プラグイン名とパラメータが同一の重複です (位置 {0} と {1})。おそらく不要です。 | 插件名称和参数完全相同的重复项（位置 {0} 和 {1}），可能是多余的。 | 플러그인 이름과 매개변수가 동일한 중복입니다 (위치 {0} 및 {1}). 불필요할 수 있습니다.
Ignored ({0}) | 無視 ({0}) | 已忽略 ({0}) | 무시됨 ({0})
Should load before "{0}" (@orderBefore) but the order is reversed. | 「{0}」より前に読み込む必要があります (@orderBefore) が、順序が逆になっています。 | 应在“{0}”之前加载 (@orderBefore)，但顺序相反。 | "{0}"보다 먼저 로드되어야 하지만 (@orderBefore) 순서가 반대로 되어 있습니다.
Size differs: {0} ({1}, expected {2}) | サイズが異なります: {0} ({1}、期待値 {2}) | 大小不一致：{0}（{1}，应为 {2}） | 크기가 다릅니다: {0} ({1}, 예상 {2})
Text is taken raw as in the .rpy (\n, \" and {i} tags kept). Decompile the .rpyc first if there is no .rpy. | テキストは .rpy の内容そのまま取得されます (\n、\" や {i} タグは保持)。.rpy がない場合は先に .rpyc を逆コンパイルしてください。 | 文本按 .rpy 中的原样读取（保留 \n、\" 和 {i} 标签）。如果没有 .rpy，请先反编译 .rpyc。 | 텍스트는 .rpy에 있는 그대로 가져옵니다 (\n, \" 및 {i} 태그 유지). .rpy가 없으면 먼저 .rpyc를 디컴파일하세요.
Decoded: {0} → {1} | デコード結果: {0} → {1} | 已解码：{0} → {1} | 디코딩됨: {0} → {1}
Could not read the folder: {0} | フォルダを読み取れませんでした: {0} | 无法读取文件夹：{0} | 폴더를 읽을 수 없습니다: {0}
From the internet ({0}) | インターネットから ({0}) | 来自互联网 ({0}) | 인터넷에서 ({0})
Extract game archives (RPA, XP3, PFS) | ゲームのアーカイブを展開 (RPA, XP3, PFS) | 解包游戏压缩包（RPA、XP3、PFS） | 게임 아카이브 풀기 (RPA, XP3, PFS)
Tap to select… | タップして選択… | 点按选择… | 탭하여 선택…
Format | 形式 | 格式 | 형식
Extract Archive | アーカイブを展開 | 解包压缩包 | 아카이브 풀기
Language | 言語 | 语言 | 언어
Green | 緑 | 绿色 | 초록
Red | 赤 | 红色 | 빨강
Failed to read | 読み取りに失敗しました | 读取失败 | 읽지 못했습니다
{0}: {1} files | {0}: {1} 個のファイル | {0}：{1} 个文件 | {0}: 파일 {1}개
Saving the result… | 結果を保存中… | 正在保存结果… | 결과 저장 중…
Yes, cancel | はい、キャンセルします | 是，取消 | 예, 취소합니다
Select files | ファイルを選択 | 选择文件 | 파일 선택
Not detected | 検出されませんでした | 未检测到 | 감지되지 않음
Failed | 失敗 | 失败 | 실패
Copy log | ログをコピー | 复制日志 | 로그 복사
Tool settings | ツール設定 | 工具设置 | 도구 설정
Default output folder | 既定の出力フォルダ | 默认输出文件夹 | 기본 출력 폴더
Keep screen on while running | 実行中は画面をオンにしておく | 运行时保持屏幕常亮 | 실행 중 화면 켜 두기
Checking… {0} / {1} | 確認中… {0} / {1} | 正在检查… {0} / {1} | 확인 중… {0} / {1}
Total size (found / expected) | 合計サイズ (検出 / 期待値) | 总大小（实际 / 应为） | 총 크기 (발견 / 예상)
{0} problems found | {0} 件の問題が見つかりました | 发现 {0} 个问题 | 문제 {0}개를 발견했습니다
Too large to preview (max {0}) | 大きすぎてプレビューできません (最大 {0}) | 文件过大，无法预览（最大 {0}） | 너무 커서 미리 볼 수 없습니다 (최대 {0})
Select results | 結果を選択 | 选择结果 | 결과 선택
Unpack & pack visual novel engine archives | ビジュアルノベルエンジンのアーカイブを展開・パック | 解包和打包视觉小说引擎压缩包 | 비주얼 노벨 엔진 아카이브 풀기 및 묶기
RPGM Tools | RPGM ツール | RPGM 工具 | RPGM 도구
Save Editor | セーブエディタ | 存档编辑器 | 세이브 편집기
Turn .rpgmvp .rpgmvo .rpgmvm files back into normal files | .rpgmvp .rpgmvo .rpgmvm ファイルを通常のファイルに戻す | 将 .rpgmvp .rpgmvo .rpgmvm 文件还原为普通文件 | .rpgmvp .rpgmvo .rpgmvm 파일을 일반 파일로 되돌리기
Export Save | セーブをエクスポート | 导出存档 | 세이브 내보내기
Asset Folder | アセットフォルダ | 资源文件夹 | 에셋 폴더
Search ID or value | ID または値を検索 | 搜索 ID 或值 | ID 또는 값 검색
items | アイテム | 物品 | 아이템
Armors | 防具 | 防具 | 방어구
Invalid value: {0} | 無効な値: {0} | 无效的值：{0} | 잘못된 값: {0}
Encryption key not found | 暗号化キーが見つかりません | 未找到加密密钥 | 암호화 키를 찾을 수 없습니다
Encryption key (32 hex characters, optional) | 暗号化キー (16進数32文字、省略可) | 加密密钥（32 位十六进制字符，可选） | 암호화 키 (16진수 32자, 선택 사항)
Translation file | 翻訳ファイル | 翻译文件 | 번역 파일
Save file | セーブファイル | 存档文件 | 세이브 파일
Back up the original save before replacing it in the game. | ゲームで置き換える前に、元のセーブをバックアップしてください。 | 在游戏中替换之前，请先备份原存档。 | 게임에서 교체하기 전에 원본 세이브를 백업하세요.
Values applied | 値を適用しました | 已应用值 | 값을 적용했습니다
No encryption key found. Enter one manually or choose a folder that contains data/System.json | 暗号化キーが見つかりません。手動で入力するか、data/System.json を含むフォルダを選択してください | 未找到加密密钥。请手动输入，或选择包含 data/System.json 的文件夹 | 암호화 키를 찾을 수 없습니다. 직접 입력하거나 data/System.json이 들어 있는 폴더를 선택하세요
Unknown save format (only RPG Maker MV/MZ saves are supported) | 不明なセーブ形式です (RPG Maker MV/MZ のセーブのみ対応) | 未知的存档格式（仅支持 RPG Maker MV/MZ 存档） | 알 수 없는 세이브 형식입니다 (RPG Maker MV/MZ 세이브만 지원)
Done: {0} texts replaced in {1} files | 完了: {1} 個のファイルで {0} 件のテキストを置き換えました | 完成：在 {1} 个文件中替换了 {0} 条文本 | 완료: 파일 {1}개에서 텍스트 {0}개를 교체했습니다
Data folder (Optional) | データフォルダ (省略可) | 数据文件夹（可选） | 데이터 폴더 (선택 사항)
Bulk actions | 一括操作 | 批量操作 | 일괄 작업
Apply to all characters | すべてのキャラクターに適用 | 应用到所有角色 | 모든 캐릭터에 적용
Replaced | 置換済み | 已替换 | 교체됨
…and {0} more warnings | …ほか警告 {0} 件 | …还有 {0} 条警告 | …경고 {0}개 더 있음
Enter or detect the key first to preview images | 画像をプレビューするには、先にキーを入力または検出してください | 请先输入或检测密钥以预览图片 | 이미지를 미리 보려면 먼저 키를 입력하거나 감지하세요
Warning: missing parts: {0}. The save may not load correctly | 警告: 不足している部分: {0}。セーブが正しく読み込めない可能性があります | 警告：缺少部分：{0}。存档可能无法正确加载 | 경고: 누락된 부분: {0}. 세이브가 올바르게 로드되지 않을 수 있습니다
Fill in translations for an exported text file (RPG Maker or VN) | エクスポートしたテキストファイル (RPG Maker または VN) の翻訳を入力 | 为导出的文本文件（RPG Maker 或 VN）填写翻译 | 내보낸 텍스트 파일(RPG Maker 또는 VN)의 번역 입력
Search text | テキストを検索 | 搜索文本 | 텍스트 검색
Fill in at least one translation first | 先に翻訳を 1 件以上入力してください | 请先至少填写一条翻译 | 먼저 번역을 하나 이상 입력하세요
Draft saved: {0} | 下書きを保存しました: {0} | 草稿已保存：{0} | 임시 저장됨: {0}
Editor Settings | エディタ設定 | 编辑器设置 | 편집기 설정
Max characters per line | 1 行あたりの最大文字数 | 每行最大字符数 | 줄당 최대 글자 수
{0} texts restored | {0} 件のテキストを復元しました | 已还原 {0} 条文本 | 텍스트 {0}개를 복원했습니다
A list of original term → translation pairs. Apply fills empty entries whose original text is exactly a term, and replaces leftover original terms inside translations you already wrote. Terms found in an entry's original text also appear as tap-to-insert suggestions under its translation field. | 原文の用語 → 訳語のペアの一覧です。「適用」を実行すると、原文が用語と完全に一致する空の項目が埋められ、すでに入力済みの訳文に残っている原文の用語も置き換えられます。項目の原文に含まれる用語は、訳文欄の下にタップで挿入できる候補としても表示されます。 | 原文术语 → 译文的配对列表。执行“应用”会填充原文与术语完全一致的空条目，并替换你已写好的译文中残留的原文术语。条目原文中出现的术语也会作为点按即可插入的建议显示在其译文栏下方。 | 원문 용어 → 번역 쌍의 목록입니다. 적용하면 원문이 용어와 정확히 일치하는 빈 항목을 채우고, 이미 작성한 번역 안에 남아 있는 원문 용어를 교체합니다. 항목의 원문에 있는 용어는 번역 입력란 아래에 탭하여 삽입할 수 있는 제안으로도 표시됩니다.
Copy translation | 翻訳をコピー | 复制翻译 | 번역 복사
Edited | 編集済み | 已编辑 | 편집됨
Auto-fill control codes | 制御文字を自動入力 | 自动填充控制码 | 제어 코드 자동 입력
Auto-save editor draft | エディタの下書きを自動保存 | 自动保存编辑器草稿 | 편집기 초안 자동 저장
Auto-save every {0} min | {0} 分ごとに自動保存 | 每 {0} 分钟自动保存 | {0}분마다 자동 저장
Skipped {0}: {1} | {0} をスキップしました: {1} | 已跳过 {0}：{1} | {0}을(를) 건너뜀: {1}
Merge | 結合 | 合并 | 병합
Could not read or write the file | ファイルを読み書きできませんでした | 无法读取或写入文件 | 파일을 읽거나 쓸 수 없습니다
With a game-library look that can load several game assets without unpacking the files, as the second tab (after Home). The (+) icon adds a game: pick the game folder, fill in Game Name (auto-filled from the folder name, editable), press Next, then pick an optional cover (if empty, the game icon is used automatically when found) and Add. Search filters the list, Refresh re-checks the folders. The three-dot menu on a card: Rename, Change Cover, Delete Folder (this only removes the list entry, not the real folder or files). Tap a card to open Audio, Images, Video and Text: previews of the game assets with search, sorting, a mini audio player, an image viewer (zoom, swipe), a video player and a text viewer (encoding choice, dialogue extracted from scripts). Encrypted RPG Maker MV/MZ assets are previewed automatically (key from System.json) without changing the original files. Game archives (xp3, rpa, pfs, etc.; every format Unpack Archive supports) are scanned automatically and their contents appear in all four menus with the archive path/file name; audio and video from archives are extracted temporarily to the cache when played. The list is saved so an already scanned game opens instantly without scanning again; folder changes are checked silently in the background and the list is updated only if something changed (the reload button on the game page forces a rescan). Each menu has sorting (name/size, ascending/descending) and pages (Audio and Text 50 files, Images 60, Video 20 per page). The preview cache and its limit (200 MB to 10 GB, default 1 GB) are set in the Settings tab. Below the four menus is an info card (cover, engine, file count, archives read/failed, media loaded/failed; failures are counted as media turn out not to be viewable, e.g. encrypted). Long-press a file, or tap the select-mode icon at the right of "Favorites only", to select several: Extract (to a chosen folder; archive and encrypted files are decrypted), Share (max 20 files / 200 MB) and Favorite; a Favorites only filter is on each list. Internet covers: the cover window has Auto search (VNDB, NextMoe, Steam, then Bing; uses the first result of the first source that has one) and Manual search (search field, source VNDB/NextMoe/Steam/Bing, max 6 results). The cloud icon on the main screen auto-searches covers for all games. The engine label on covers can be turned on in Settings > System Settings (off by default). The sort menu has a Random option: every time it is chosen the list is reshuffled. Auto search always tries VNDB first, then NextMoe, Steam and finally Bing. In every paged list, tap the "Page x / y" label to open "Go to page" and jump straight to a page. | ゲームライブラリ風の画面で、複数のゲームアセットをファイルを展開せずに読み込めます。2番目のタブ（ホームの次）です。(+)アイコンでゲームを追加します。ゲームフォルダを選び、ゲーム名(フォルダ名から自動入力され、編集できます)を入力して「次へ」を押し、任意でカバーを選んで(空の場合は、見つかればゲームのアイコンが自動的に使われます)「追加」を押します。「検索」でリストを絞り込み、「更新」でフォルダを再確認します。カードの三点メニューには、名前変更、カバー変更、フォルダ削除があります(これはリストの項目を削除するだけで、実際のフォルダやファイルは削除されません)。カードをタップすると、音声、画像、動画、テキストが開きます。ゲームアセットのプレビューで、検索、並べ替え、ミニ音声プレーヤー、画像ビューア(ズーム、スワイプ)、動画プレーヤー、テキストビューア(エンコーディング選択、スクリプトから抽出したセリフ)を使えます。暗号化されたRPG Maker MV/MZのアセットは、元のファイルを変更せずに自動でプレビューされます(キーはSystem.jsonから取得します)。ゲームのアーカイブ(xp3、rpa、pfsなど。アーカイブ展開が対応するすべての形式)は自動的にスキャンされ、その内容がアーカイブのパスやファイル名とともに4つすべてのメニューに表示されます。アーカイブ内の音声と動画は、再生時に一時的にキャッシュへ展開されます。リストは保存されるため、スキャン済みのゲームは再スキャンなしですぐに開きます。フォルダの変更はバックグラウンドで静かに確認され、変更があった場合のみリストが更新されます(ゲームページの再読み込みボタンで強制的に再スキャンできます)。各メニューには並べ替え(名前/サイズ、昇順/降順)とページ分割があります(1ページあたり、音声とテキストは50ファイル、画像は60、動画は20)。プレビューキャッシュとその上限(200 MB〜10 GB、初期値は1 GB)は設定タブで指定します。4つのメニューの下には情報カードがあります(カバー、エンジン、ファイル数、読み込めた/失敗したアーカイブ、読み込めた/失敗したメディア。失敗数は、暗号化などで表示できないメディアが判明するたびに加算されます)。ファイルを長押しするか、「お気に入りのみ」の右にある選択モードのアイコンをタップすると複数選択でき、抽出(選んだフォルダへ。アーカイブ内や暗号化されたファイルは復号されます)、共有(最大20ファイル/200 MB)、お気に入り登録ができます。各リストには「お気に入りのみ」フィルターがあります。インターネットカバー:カバーのウィンドウには、自動検索(VNDB、NextMoe、Steam、Bingの順に試し、結果のある最初のソースの先頭の結果を使います)と手動検索(検索欄、ソースはVNDB/NextMoe/Steam/Bing、最大6件)があります。メイン画面の雲アイコンは、すべてのゲームのカバーを自動検索します。カバーのエンジンラベルは、設定 > システム設定で表示できます(初期状態ではオフ)。並べ替えメニューにはランダムがあり、選ぶたびにリストがシャッフルされます。自動検索は常にVNDB、NextMoe、Steam、最後にBingの順で試します。ページ分割されたすべてのリストで、「ページ x / y」のラベルをタップすると「ページ移動」が開き、目的のページへ直接移動できます。 | 采用游戏库的外观，可以在不解包文件的情况下加载多个游戏资源，是第二个标签页（主页之后）。点击(+)图标添加游戏：选择游戏文件夹，填写游戏名称(根据文件夹名自动填入，可编辑)，点击“下一步”，然后可选择封面(留空时，如果能找到游戏图标，会自动使用游戏图标)，最后点击“添加”。“搜索”用于筛选列表，“刷新”用于重新检查文件夹。卡片上的三点菜单包括：重命名、更换封面、删除文件夹(这只会移除列表中的条目，不会删除真实的文件夹或文件)。点按卡片可打开音频、图片、视频和文本：这是游戏资源的预览，支持搜索、排序、迷你音频播放器、图片查看器(缩放、滑动)、视频播放器和文本查看器(可选择编码，可提取脚本中的对话)。加密的RPG Maker MV/MZ资源会被自动预览(密钥取自System.json)，不会修改原始文件。游戏压缩包(xp3、rpa、pfs等；解包压缩包支持的所有格式)会被自动扫描，其内容会连同压缩包路径/文件名显示在全部四个菜单中；播放时，压缩包内的音频和视频会被临时解压到缓存。列表会被保存，因此已扫描过的游戏可以立即打开，无需再次扫描；文件夹的变化会在后台静默检查，只有发生变化时才会更新列表(游戏页面上的重新加载按钮可强制重新扫描)。每个菜单都有排序(名称/大小，升序/降序)和分页(每页：音频和文本50个文件，图片60个，视频20个)。预览缓存及其上限(200 MB至10 GB，默认1 GB)在“设置”标签页中设定。四个菜单下方有一张信息卡片(封面、引擎、文件数、已读取/失败的压缩包、已加载/失败的媒体；当发现媒体无法查看时，例如已加密，才会计入失败数)。长按文件，或点按“仅收藏”右侧的选择模式图标，即可多选：提取(到所选文件夹；压缩包内的文件和加密文件会被解密)、分享(最多20个文件/200 MB)和收藏；每个列表都有“仅收藏”筛选。网络封面：封面窗口提供自动搜索(依次为VNDB、NextMoe、Steam，然后是Bing；使用第一个有结果的来源的第一条结果)和手动搜索(搜索框，来源可选VNDB/NextMoe/Steam/Bing，最多6条结果)。主界面上的云图标会为所有游戏自动搜索封面。封面上的引擎标签可以在“设置”>“系统设置”中开启(默认关闭)。排序菜单中有“随机”选项：每次选择都会重新打乱列表。自动搜索始终先尝试VNDB，然后是NextMoe、Steam，最后是Bing。在每个分页列表中，点按“第 x / y 页”标签即可打开“跳转到页面”，直接跳到某一页。 | 게임 라이브러리 형태로, 여러 게임 에셋을 파일을 풀지 않고도 불러올 수 있습니다. 두 번째 탭입니다(홈 다음). (+) 아이콘으로 게임을 추가합니다. 게임 폴더를 선택하고, 게임 이름(폴더 이름에서 자동으로 채워지며 수정할 수 있습니다)을 입력한 뒤 '다음'을 누릅니다. 이후 선택 사항으로 커버를 고르고(비워 두면 게임 아이콘이 발견될 경우 자동으로 사용됩니다) '추가'를 누릅니다. '검색'은 목록을 걸러 내고, '새로고침'은 폴더를 다시 확인합니다. 카드의 점 세 개 메뉴에는 이름 변경, 커버 변경, 폴더 삭제가 있습니다(목록의 항목만 지울 뿐, 실제 폴더나 파일은 삭제되지 않습니다). 카드를 탭하면 오디오, 이미지, 비디오, 텍스트가 열립니다. 게임 에셋을 미리 볼 수 있으며 검색, 정렬, 미니 오디오 플레이어, 이미지 뷰어(확대/축소, 스와이프), 비디오 플레이어, 텍스트 뷰어(인코딩 선택, 스크립트에서 추출한 대사)를 지원합니다. 암호화된 RPG Maker MV/MZ 에셋은 원본 파일을 바꾸지 않고 자동으로 미리 보기가 됩니다(키는 System.json에서 가져옵니다). 게임 아카이브(xp3, rpa, pfs 등 아카이브 풀기가 지원하는 모든 형식)는 자동으로 스캔되며, 그 내용이 아카이브 경로/파일 이름과 함께 네 개의 모든 메뉴에 표시됩니다. 아카이브 안의 오디오와 비디오는 재생할 때 캐시에 임시로 추출됩니다. 목록은 저장되므로 이미 스캔한 게임은 다시 스캔하지 않고 바로 열립니다. 폴더 변경은 백그라운드에서 조용히 확인되며, 변경 사항이 있을 때만 목록이 업데이트됩니다(게임 페이지의 다시 불러오기 버튼으로 강제로 재스캔할 수 있습니다). 각 메뉴에는 정렬(이름/크기, 오름차순/내림차순)과 페이지 나누기가 있습니다(페이지당 오디오와 텍스트는 50개 파일, 이미지는 60개, 비디오는 20개). 미리 보기 캐시와 그 한도(200 MB~10 GB, 기본 1 GB)는 설정 탭에서 지정합니다. 네 개의 메뉴 아래에는 정보 카드가 있습니다(커버, 엔진, 파일 수, 읽은/실패한 아카이브, 불러온/실패한 미디어. 암호화 등으로 미디어를 볼 수 없다고 확인될 때마다 실패 수가 집계됩니다). 파일을 길게 누르거나 '즐겨찾기만' 오른쪽의 선택 모드 아이콘을 탭하면 여러 개를 선택할 수 있으며, 추출(선택한 폴더로. 아카이브 안의 파일과 암호화된 파일은 복호화됩니다), 공유(최대 20개 파일/200 MB), 즐겨찾기를 할 수 있습니다. 각 목록에는 '즐겨찾기만' 필터가 있습니다. 인터넷 커버: 커버 창에는 자동 검색(VNDB, NextMoe, Steam, 그다음 Bing 순서로 시도하며, 결과가 있는 첫 번째 소스의 첫 번째 결과를 사용합니다)과 수동 검색(검색창, 소스는 VNDB/NextMoe/Steam/Bing, 최대 6개 결과)이 있습니다. 메인 화면의 구름 아이콘은 모든 게임의 커버를 자동으로 검색합니다. 커버의 엔진 라벨은 설정 > 시스템 설정에서 켤 수 있습니다(기본값은 꺼짐). 정렬 메뉴에는 무작위 옵션이 있으며, 선택할 때마다 목록이 다시 섞입니다. 자동 검색은 항상 VNDB를 먼저, 그다음 NextMoe, Steam, 마지막으로 Bing을 시도합니다. 페이지로 나뉜 모든 목록에서 'x / y 페이지' 라벨을 탭하면 '페이지로 이동'이 열려 원하는 페이지로 바로 이동할 수 있습니다.
"""

    const val T5 = """
Create an archive from a folder.\n• Choose the archive format (the engine name is shown). Only writable formats are listed.\n• Pick the input folder, enter the output file name and format options (compression, version, encoding, key).\n• Fill the ignore filter for files that must not be packed. | フォルダからアーカイブを作成します。\n• アーカイブ形式を選びます(エンジン名が表示されます)。書き込み可能な形式のみが表示されます。\n• 入力フォルダを選び、出力ファイル名と形式のオプション(圧縮、バージョン、エンコーディング、キー)を入力します。\n• パックしないファイルには、除外フィルターを設定します。 | 从文件夹创建压缩包。\n• 选择压缩包格式(会显示引擎名称)。只列出可写入的格式。\n• 选择输入文件夹，输入输出文件名和格式选项(压缩、版本、编码、密钥)。\n• 为不需要打包的文件填写忽略过滤规则。 | 폴더에서 아카이브를 만듭니다.\n• 아카이브 형식을 선택합니다(엔진 이름이 표시됩니다). 쓰기가 가능한 형식만 나열됩니다.\n• 입력 폴더를 선택하고, 출력 파일 이름과 형식 옵션(압축, 버전, 인코딩, 키)을 입력합니다.\n• 묶지 않을 파일에는 제외 필터를 입력합니다.
Support Tools > File & Folder Inspector > Duplicate File Finder | サポートツール > ファイル・フォルダー検査 > 重複ファイル検索 | 支持工具 > 文件与文件夹检查器 > 重复文件查找器 | 지원 도구 > 파일 및 폴더 검사기 > 중복 파일 찾기
Support Tools > File Toolkit > File Splitter | サポートツール > ファイルツールキット > ファイル分割 | 支持工具 > 文件工具箱 > 文件分割器 | 지원 도구 > 파일 도구 상자 > 파일 분할기
VN Tools > Siglus Engine | VNツール > Siglus Engine | VN工具 > Siglus Engine | VN 도구 > Siglus Engine
RPGM Tools > Assets | RPGMツール > アセット | RPGM工具 > 资源 | RPGM 도구 > 에셋
RPGM Tools > Plugin Manager | RPGMツール > プラグインマネージャー | RPGM工具 > 插件管理器 | RPGM 도구 > 플러그인 관리자
File & Folder Inspector > File Inspection | ファイル・フォルダー検査 > ファイル検査 | 文件与文件夹检查器 > 文件检查 | 파일 및 폴더 검사기 > 파일 검사
File & Folder Inspector > Translation Scan | ファイル・フォルダー検査 > 翻訳スキャン | 文件与文件夹检查器 > 翻译扫描 | 파일 및 폴더 검사기 > 번역 스캔
Does this app need internet? | このアプリにはインターネットが必要ですか? | 这个应用需要联网吗？ | 이 앱은 인터넷이 필요한가요?
Why are extracted file names garbled? | 展開したファイル名が文字化けするのはなぜですか? | 为什么解包出来的文件名是乱码？ | 추출한 파일 이름이 깨지는 이유는 무엇인가요?
Full unpack vs Select Files? | 全体展開とファイル選択の違いは何ですか? | 完整解包与选择文件有什么区别？ | 전체 풀기와 파일 선택의 차이는 무엇인가요?
What are the control-code warnings in the editor? | エディタのコントロールコードの警告とは何ですか? | 编辑器中的控制码警告是什么意思？ | 편집기의 제어 코드 경고는 무엇인가요?
What is the difference between Check extracted files and Check packing integrity? | 「展開したファイルを確認」と「パックの整合性を確認」の違いは何ですか? | “检查提取的文件”和“检查打包完整性”有什么区别？ | '추출된 파일 확인'과 '묶기 무결성 확인'의 차이는 무엇인가요?
Does the Plugin Scanner change my original plugins? | プラグインスキャナーは元のプラグインを変更しますか? | 插件扫描器会修改我的原始插件吗？ | 플러그인 스캐너가 원본 플러그인을 변경하나요?
Plain text with the status, information, findings and checksums (or the list of differences). Open it in any text editor and send it to the game creator or the developer when reporting. | ステータス、情報、検出結果、チェックサム(または差分のリスト)を含むプレーンテキストです。任意のテキストエディタで開けます。報告の際は、ゲームの制作者や開発者に送ってください。 | 纯文本，包含状态、信息、发现的问题和校验和(或差异列表)。可用任何文本编辑器打开，反馈问题时可发给游戏作者或开发者。 | 상태, 정보, 발견 사항, 체크섬(또는 차이 목록)이 담긴 일반 텍스트입니다. 아무 텍스트 편집기로나 열 수 있으며, 문제를 신고할 때 게임 제작자나 개발자에게 보내세요.
It extracts every file of the archive to an empty sink and compares checksums when available, so corrupt files are found. It is as slow as extracting the whole archive. | アーカイブ内のすべてのファイルを空の出力先に展開し、チェックサムがある場合は照合するため、破損したファイルを検出できます。アーカイブ全体を展開するのと同じ時間がかかります。 | 它会把压缩包中的每个文件提取到一个空的输出目标，并在有校验和时进行比对，因此能发现损坏的文件。速度与提取整个压缩包一样慢。 | 아카이브의 모든 파일을 빈 출력 대상에 추출하고, 체크섬이 있으면 비교하므로 손상된 파일을 찾아낼 수 있습니다. 아카이브 전체를 추출하는 것만큼 오래 걸립니다.
The archive may use a game-specific key, be truncated from a bad download, or use a format version that is not supported yet. Use File Inspection to see the cause. | アーカイブがゲーム固有のキーを使っているか、ダウンロードの不具合で途中までしかないか、まだ対応していない形式バージョンを使っている可能性があります。原因はファイル検査で確認してください。 | 压缩包可能使用了游戏专用的密钥，可能因下载不完整而被截断，也可能使用了尚不支持的格式版本。请使用文件检查查看原因。 | 아카이브가 게임 전용 키를 사용하거나, 잘못된 다운로드로 일부가 잘렸거나, 아직 지원되지 않는 형식 버전을 사용할 수 있습니다. 원인은 파일 검사에서 확인하세요.
Run Key Finder (main menu) on the game folder; copy the Verified key and paste it into the Key option. A Candidate status means the key is only the best guess. | ゲームフォルダに対してキーファインダー(メインメニュー)を実行し、確認済みのキーをコピーして、キーのオプションに貼り付けてください。候補というステータスは、そのキーが最も有力な推測にすぎないことを意味します。 | 对游戏文件夹运行密钥查找器(主菜单)；复制已验证的密钥，粘贴到“密钥”选项中。“候选”状态表示该密钥只是最接近的猜测。 | 게임 폴더에 대해 키 파인더(메인 메뉴)를 실행하고, 확인된 키를 복사하여 키 옵션에 붙여넣으세요. 후보 상태는 그 키가 가장 유력한 추측일 뿐이라는 뜻입니다.
The file is probably incomplete or corrupt. Download it again and verify the checksum in File Inspection. If the format is right but reading fails, try changing the Filename encoding. | ファイルが不完全か破損している可能性があります。もう一度ダウンロードし、ファイル検査でチェックサムを確認してください。形式は正しいのに読み込みに失敗する場合は、ファイル名のエンコーディングを変更してみてください。 | 文件可能不完整或已损坏。请重新下载，并在文件检查中核对校验和。如果格式正确但读取失败，请尝试更改文件名编码。 | 파일이 불완전하거나 손상되었을 가능성이 큽니다. 다시 다운로드하고 파일 검사에서 체크섬을 확인하세요. 형식이 맞는데도 읽기에 실패한다면 파일 이름 인코딩을 바꿔 보세요.
Make sure the version matches: MV uses .rpgmvp/.rpgmvo/.rpgmvm, MZ uses .png_/.ogg_/.m4a_. The key is read from System.json; make sure that file is in the chosen folder. | バージョンが一致しているか確認してください。MVは.rpgmvp/.rpgmvo/.rpgmvm、MZは.png_/.ogg_/.m4a_を使います。キーはSystem.jsonから読み取られるため、選んだフォルダにこのファイルがあることを確認してください。 | 请确认版本匹配：MV使用.rpgmvp/.rpgmvo/.rpgmvm，MZ使用.png_/.ogg_/.m4a_。密钥从System.json中读取，请确保该文件位于所选文件夹中。 | 버전이 일치하는지 확인하세요. MV는 .rpgmvp/.rpgmvo/.rpgmvm, MZ는 .png_/.ogg_/.m4a_를 사용합니다. 키는 System.json에서 읽으므로, 선택한 폴더에 이 파일이 있는지 확인하세요.
Enable background processing in Settings or keep the screen on. For big archives do not close the app until it finishes. | 設定でバックグラウンド処理を有効にするか、画面を点灯したままにしてください。大きなアーカイブは、完了するまでアプリを閉じないでください。 | 请在设置中启用后台处理，或保持屏幕常亮。处理大型压缩包时，请在完成前不要关闭应用。 | 설정에서 백그라운드 처리를 켜거나 화면을 켜 두세요. 큰 아카이브는 작업이 끝날 때까지 앱을 닫지 마세요.
The archive was probably damaged during download or copying. Download it again. If only a few files are listed, extract the rest with Select Files. | ダウンロードやコピーの途中でアーカイブが破損した可能性があります。もう一度ダウンロードしてください。一部のファイルしか表示されない場合は、残りをファイル選択で展開してください。 | 压缩包可能在下载或复制过程中损坏。请重新下载。如果只列出了少量文件，请用选择文件提取其余文件。 | 다운로드나 복사 중에 아카이브가 손상되었을 가능성이 큽니다. 다시 다운로드하세요. 일부 파일만 나열된다면 나머지는 파일 선택으로 추출하세요.
Quick start | クイックスタート | 快速入门 | 빠른 시작
Support Tools > File Name Optimizer | サポートツール > ファイル名オプティマイザー | 支持工具 > 文件名优化器 | 지원 도구 > 파일 이름 최적화
Finds identical files in a folder and its subfolders.\n• Pick a folder; the app groups files by size and then compares their content with SHA-256 (with progress and a Cancel button).\n• Results are shown per group. By default every file in a group is selected except one; tap a file to change the selection. One file in each group always stays.\n• The Delete button permanently deletes the selected files after a confirmation. | フォルダとそのサブフォルダ内にある同一のファイルを探します。\n• フォルダを選ぶと、アプリはファイルをサイズでグループ化し、その後SHA-256で内容を比較します(進行状況とキャンセルボタンが表示されます)。\n• 結果はグループごとに表示されます。初期状態では、各グループで1つを除くすべてのファイルが選択されています。ファイルをタップすると選択を変更できます。各グループで必ず1つのファイルが残ります。\n• 削除ボタンは、確認のあと、選択したファイルを完全に削除します。 | 在文件夹及其子文件夹中查找相同的文件。\n• 选择一个文件夹；应用先按大小对文件分组，再用SHA-256比较其内容(显示进度，并有取消按钮)。\n• 结果按组显示。默认情况下，每组中除一个文件外其余都被选中；点按文件可更改选择。每组中始终会保留一个文件。\n• 确认后，删除按钮会永久删除所选文件。 | 폴더와 그 하위 폴더에서 동일한 파일을 찾습니다.\n• 폴더를 선택하면 앱이 파일을 크기별로 묶은 뒤 SHA-256으로 내용을 비교합니다(진행률과 취소 버튼이 표시됩니다).\n• 결과는 그룹별로 표시됩니다. 기본적으로 각 그룹에서 하나를 제외한 모든 파일이 선택됩니다. 파일을 탭하면 선택을 바꿀 수 있습니다. 각 그룹에서 파일 하나는 항상 남습니다.\n• 삭제 버튼은 확인 후 선택한 파일을 영구적으로 삭제합니다.
Splits one large file into numbered parts (.001, .002, etc.), e.g. so it can be sent or uploaded.\n• Pick the source file, then how to split: By size (size of each part in KB/MB) or By part count. The number of parts that will be made is shown before you run it (maximum 9999 parts).\n• The Create checksum option (on by default) writes a name.sha256 file with the SHA-256 of every part and of the whole file, which File Joiner uses to verify the result.\n• The base name can be changed; results are named name.001, name.002, etc. and saved to the Output Folder. The source file is not changed. | 1つの大きなファイルを、番号付きのパート(.001、.002など)に分割します。たとえば送信やアップロードのために使えます。\n• 元のファイルを選び、分割方法として「サイズ指定」(各パートのサイズをKB/MBで指定)または「パート数指定」を選びます。作成されるパート数は、実行前に表示されます(最大9999パート)。\n• チェックサムを作成するオプション(初期状態でオン)は、各パートと全体のSHA-256を記録したname.sha256ファイルを書き出します。ファイル結合はこれを使って結果を検証します。\n• ベース名は変更でき、結果はname.001、name.002などの名前で出力フォルダに保存されます。元のファイルは変更されません。 | 将一个大文件分割成带编号的分卷(.001、.002等)，例如便于发送或上传。\n• 选择源文件，然后选择分割方式：按大小(每个分卷的大小，单位KB/MB)或按分卷数。运行前会显示将生成的分卷数(最多9999个)。\n• 创建校验和选项(默认开启)会写入一个name.sha256文件，其中包含每个分卷和整个文件的SHA-256，文件合并器会用它来验证结果。\n• 基本名称可以修改；结果命名为name.001、name.002等，并保存到输出文件夹。源文件不会被修改。 | 큰 파일 하나를 번호가 붙은 조각(.001, .002 등)으로 나눕니다. 예를 들어 전송이나 업로드를 위해 사용할 수 있습니다.\n• 원본 파일을 선택한 뒤 분할 방식을 고릅니다. 크기 기준(각 조각의 크기를 KB/MB로 지정) 또는 조각 수 기준입니다. 만들어질 조각 수는 실행 전에 표시됩니다(최대 9999개).\n• 체크섬 만들기 옵션(기본값 켜짐)은 각 조각과 전체 파일의 SHA-256을 담은 name.sha256 파일을 기록하며, 파일 합치기가 이를 이용해 결과를 검증합니다.\n• 기본 이름은 변경할 수 있으며, 결과는 name.001, name.002 등의 이름으로 출력 폴더에 저장됩니다. 원본 파일은 변경되지 않습니다.
Workflow for SiglusEngine games.\n• Unpack Scene.pck via Engine List > Siglus Engine (or auto-detect). The result holds scene .dat files and _FuruArc_Siglus.meta (do not delete it).\n• The Scene.pck exe key is found automatically from the scene data and stored in _FuruArc_Siglus.meta, so you need not fill it. An encrypted Gameexe.dat needs the key: get it from Key Finder and paste it into the Key option.\n• Export Text on the scene .dat files, translate, then Import Text.\n• Pack Archive in Siglus Engine builds a new Scene.pck from the same folder. Gameexe.dat (as Gameexe.ini) and OVK voice files can be unpacked/packed too.\n• Texts are picked by filtering non-ASCII strings, so some internal strings may show up. | SiglusEngineゲームのワークフローです。\n• Scene.pckは、エンジン一覧 > Siglus Engine(または自動検出)で展開します。結果には、シーンの.datファイルと_FuruArc_Siglus.metaが含まれます(削除しないでください)。\n• Scene.pckのexeキーはシーンデータから自動的に見つかり、_FuruArc_Siglus.metaに保存されるため、入力は不要です。暗号化されたGameexe.datにはキーが必要です。キーファインダーで取得し、キーのオプションに貼り付けてください。\n• シーンの.datファイルでテキストを書き出し、翻訳してから、テキストを取り込みます。\n• Siglus Engineのアーカイブをパックは、同じフォルダから新しいScene.pckを作成します。Gameexe.dat(Gameexe.iniとして)とOVK音声ファイルも展開/パックできます。\n• テキストは非ASCII文字列を絞り込んで抽出するため、内部用の文字列が含まれることがあります。 | SiglusEngine游戏的工作流程。\n• 通过引擎列表 > Siglus Engine(或自动检测)解包Scene.pck。结果包含场景.dat文件和_FuruArc_Siglus.meta(请勿删除)。\n• Scene.pck的exe密钥会从场景数据中自动找到，并保存在_FuruArc_Siglus.meta中，因此无需填写。加密的Gameexe.dat需要密钥：请从密钥查找器获取，并粘贴到“密钥”选项中。\n• 对场景.dat文件导出文本，翻译后再导入文本。\n• Siglus Engine中的打包压缩包会用同一文件夹生成新的Scene.pck。Gameexe.dat(作为Gameexe.ini)和OVK语音文件也可以解包/打包。\n• 文本是通过筛选非ASCII字符串提取的，因此可能会混入一些内部字符串。 | SiglusEngine 게임의 작업 순서입니다.\n• 엔진 목록 > Siglus Engine(또는 자동 감지)에서 Scene.pck를 풉니다. 결과에는 장면 .dat 파일과 _FuruArc_Siglus.meta가 들어 있습니다(삭제하지 마세요).\n• Scene.pck의 exe 키는 장면 데이터에서 자동으로 찾아 _FuruArc_Siglus.meta에 저장되므로 입력할 필요가 없습니다. 암호화된 Gameexe.dat에는 키가 필요합니다. 키 파인더에서 얻어 키 옵션에 붙여넣으세요.\n• 장면 .dat 파일에서 텍스트를 내보내고, 번역한 뒤 텍스트 가져오기를 합니다.\n• Siglus Engine의 아카이브 묶기는 같은 폴더에서 새 Scene.pck를 만듭니다. Gameexe.dat(Gameexe.ini로)와 OVK 음성 파일도 풀거나 묶을 수 있습니다.\n• 텍스트는 ASCII가 아닌 문자열을 걸러서 추출하므로, 일부 내부 문자열이 함께 나타날 수 있습니다.
• Decrypt Assets: turns .rpgmvp/.rpgmvo/.rpgmvm (MV) or .png_/.ogg_/.m4a_ (MZ) back into normal files.\n• Encrypt Assets: the reverse; System.json in the output is updated with the key.\n• Unpack/Pack RGSS archives (XP .rgssad, VX .rgss2a, VX Ace .rgss3a).\n• Decrypt/Encrypt: choose File (several allowed) or Folder with the toggle above the input field. | • アセットを復号:.rpgmvp/.rpgmvo/.rpgmvm(MV)または.png_/.ogg_/.m4a_(MZ)を通常のファイルに戻します。\n• アセットを暗号化:その逆の操作です。出力先のSystem.jsonにキーが書き込まれます。\n• RGSSアーカイブの展開/パック(XPは.rgssad、VXは.rgss2a、VX Aceは.rgss3a)。\n• 復号/暗号化:入力欄の上にあるトグルで、ファイル(複数可)またはフォルダを選びます。 | • 解密资源：将.rpgmvp/.rpgmvo/.rpgmvm(MV)或.png_/.ogg_/.m4a_(MZ)还原为普通文件。\n• 加密资源：反向操作；输出中的System.json会写入密钥。\n• 解包/打包RGSS压缩包(XP为.rgssad，VX为.rgss2a，VX Ace为.rgss3a)。\n• 解密/加密：用输入框上方的开关选择文件(可多选)或文件夹。 | • 에셋 복호화: .rpgmvp/.rpgmvo/.rpgmvm(MV) 또는 .png_/.ogg_/.m4a_(MZ)를 일반 파일로 되돌립니다.\n• 에셋 암호화: 그 반대입니다. 출력의 System.json에 키가 기록됩니다.\n• RGSS 아카이브 풀기/묶기(XP는 .rgssad, VX는 .rgss2a, VX Ace는 .rgss3a).\n• 복호화/암호화: 입력란 위의 토글로 파일(여러 개 가능) 또는 폴더를 선택합니다.
Manage RPG Maker MV/MZ plugins. Four tools:\n• Plugin Scanner: pick the js/plugins folder (the game or js folder also works; plugins.js is optional for parameters) and press Scan. View all information lists every plugin with search and 50 per page. The Plugin Editing Area holds non-ASCII texts in code, annotation texts (@plugindesc, @text, @desc), code defaults, @default values and plugins.js parameters. Fill only the fields to change, pick an output folder and press Apply; only changed files are written and old files are kept as .bak. Texts can be exported (CSV/TXT/JSON) and their translation imported back.\n• Plugin.js Editor: upload plugins.js, browse the list (search, Enabled/Disabled filter, 50 per page), tap a plugin for the Enabled switch, Up/Down load order and Remove from list. Upload New Plugin then Add Plugin. An optional plugin folder gives dependency warnings (@base, @orderAfter, @orderBefore). Profiles store and apply each plugin's enabled state. Save Plugin.js writes plugins.js to the output folder (automatic .bak backup) and copies new plugins to a plugins/ subfolder.\n• Plugin Checker: match plugins.js against the plugin folder (duplicate names, missing files, unregistered files, empty files, dependencies and order).\n• plugins.js Comparer: compare two versions (added, removed, status, parameters, order).\n• In Plugin.js Editor: View Warnings opens a warnings page (50 per page); tap a plugin then View Parameters to edit parameter values (50 rows per page); Upload New Plugin appears after plugins.js is uploaded. | RPG Maker MV/MZのプラグインを管理します。4つのツールがあります。\n• プラグインスキャナー:js/pluginsフォルダを選び(ゲームフォルダやjsフォルダでも動作します。パラメータ用のplugins.jsは省略可能です)、スキャンを押します。「すべての情報を表示」では、すべてのプラグインを検索付き、1ページ50件で一覧表示します。プラグイン編集エリアには、コード内の非ASCIIテキスト、注釈テキスト(@plugindesc、@text、@desc)、コードの初期値、@default値、plugins.jsのパラメータが表示されます。変更したい項目だけを入力し、出力フォルダを選んで適用を押します。変更されたファイルのみが書き込まれ、古いファイルは.bakとして残ります。テキストはCSV/TXT/JSONで書き出し、翻訳を取り込み直せます。\n• Plugin.jsエディタ:plugins.jsをアップロードし、一覧を閲覧します(検索、有効/無効フィルター、1ページ50件)。プラグインをタップすると、有効スイッチ、読み込み順の上へ/下へ、リストから削除が使えます。新しいプラグインをアップロードしてから、プラグインを追加を押します。プラグインフォルダを任意で指定すると、依存関係の警告(@base、@orderAfter、@orderBefore)が表示されます。プロファイルは、各プラグインの有効状態を保存して適用します。Plugin.jsを保存は、plugins.jsを出力フォルダに書き出し(.bakを自動でバックアップ)、新しいプラグインをplugins/サブフォルダにコピーします。\n• プラグインチェッカー:plugins.jsとプラグインフォルダを照合します(重複する名前、不足ファイル、未登録ファイル、空のファイル、依存関係と順序)。\n• plugins.js比較:2つのバージョンを比較します(追加、削除、状態、パラメータ、順序)。\n• Plugin.jsエディタでは、警告を表示で警告ページ(1ページ50件)が開きます。プラグインをタップしてパラメータを表示を押すと、パラメータの値を編集できます(1ページ50行)。新しいプラグインをアップロードは、plugins.jsをアップロードした後に表示されます。 | 管理RPG Maker MV/MZ插件。共有四个工具：\n• 插件扫描器：选择js/plugins文件夹(选择游戏文件夹或js文件夹也可以；plugins.js用于参数，可不提供)，然后点击扫描。“查看全部信息”会列出所有插件，支持搜索，每页50个。插件编辑区包含代码中的非ASCII文本、注释文本(@plugindesc、@text、@desc)、代码默认值、@default值和plugins.js参数。只填写需要更改的字段，选择输出文件夹后点击应用；只会写入有更改的文件，旧文件保留为.bak。文本可导出(CSV/TXT/JSON)，翻译后可再导入。\n• Plugin.js编辑器：上传plugins.js，浏览列表(搜索、启用/禁用筛选，每页50个)，点按插件可使用启用开关、上移/下移加载顺序以及从列表中移除。先上传新插件，再点击添加插件。可选的插件文件夹会提供依赖关系警告(@base、@orderAfter、@orderBefore)。配置文件用于保存并应用每个插件的启用状态。保存Plugin.js会把plugins.js写入输出文件夹(自动生成.bak备份)，并把新插件复制到plugins/子文件夹。\n• 插件检查器：将plugins.js与插件文件夹进行比对(重名、缺失文件、未注册文件、空文件、依赖关系和顺序)。\n• plugins.js比较器：比较两个版本(新增、移除、状态、参数、顺序)。\n• 在Plugin.js编辑器中：查看警告会打开警告页面(每页50个)；点按插件，再点击查看参数即可编辑参数值(每页50行)；上传新插件在上传plugins.js之后才会出现。 | RPG Maker MV/MZ 플러그인을 관리합니다. 네 가지 도구가 있습니다.\n• 플러그인 스캐너: js/plugins 폴더를 선택하고(게임 폴더나 js 폴더도 가능하며, 파라미터용 plugins.js는 선택 사항입니다) 스캔을 누릅니다. 모든 정보 보기는 모든 플러그인을 검색 기능과 함께 페이지당 50개씩 나열합니다. 플러그인 편집 영역에는 코드 속 ASCII가 아닌 텍스트, 주석 텍스트(@plugindesc, @text, @desc), 코드 기본값, @default 값, plugins.js 파라미터가 들어 있습니다. 변경할 항목만 입력하고 출력 폴더를 선택한 뒤 적용을 누릅니다. 변경된 파일만 기록되며 이전 파일은 .bak으로 보관됩니다. 텍스트는 내보내고(CSV/TXT/JSON) 번역본을 다시 가져올 수 있습니다.\n• Plugin.js 편집기: plugins.js를 업로드하고 목록을 둘러봅니다(검색, 사용/사용 안 함 필터, 페이지당 50개). 플러그인을 탭하면 사용 스위치, 로드 순서 위로/아래로, 목록에서 제거를 쓸 수 있습니다. 새 플러그인 업로드 후 플러그인 추가를 누릅니다. 플러그인 폴더를 선택적으로 지정하면 의존성 경고(@base, @orderAfter, @orderBefore)가 표시됩니다. 프로필은 각 플러그인의 사용 상태를 저장하고 적용합니다. Plugin.js 저장은 plugins.js를 출력 폴더에 기록하고(.bak 자동 백업) 새 플러그인을 plugins/ 하위 폴더에 복사합니다.\n• 플러그인 검사기: plugins.js를 플러그인 폴더와 대조합니다(중복 이름, 누락된 파일, 등록되지 않은 파일, 빈 파일, 의존성과 순서).\n• plugins.js 비교기: 두 버전을 비교합니다(추가, 제거, 상태, 파라미터, 순서).\n• Plugin.js 편집기에서: 경고 보기는 경고 페이지를 엽니다(페이지당 50개). 플러그인을 탭한 뒤 파라미터 보기를 누르면 파라미터 값을 편집할 수 있습니다(페이지당 50행). 새 플러그인 업로드는 plugins.js를 업로드한 뒤에 나타납니다.
Pick one archive or script (VN or RPGM).\n• The banner above the results: green = healthy, yellow = warnings, red = problems.\n• Archive: format, engine, file count, format match, duplicate names. Archive Contents browses the files, Unpack this archive opens the Unpack screen directly.\n• Compute Checksum shows CRC32/MD5/SHA-256. Paste a hash from the source site into the "Match" field to be sure the download is intact.\n• Check Integrity extracts every file to an empty sink to find corrupt files.\n• Script: size, type, engine, encoding, encrypted or not, and wrong code or tags.\n• Unrecognised files show a guess of the engine from their extension.\n• When the content reads as text, the View content as text button opens a paged preview screen (50 KB per page) that can be copied page by page. | アーカイブまたはスクリプト(VNまたはRPGM)を1つ選びます。\n• 結果の上のバナー:緑は正常、黄色は警告、赤は問題を表します。\n• アーカイブ:形式、エンジン、ファイル数、形式の一致、重複する名前。アーカイブの内容でファイルを閲覧でき、このアーカイブを展開すると展開画面が直接開きます。\n• チェックサムを計算では、CRC32/MD5/SHA-256が表示されます。配布元サイトのハッシュを「照合」欄に貼り付けると、ダウンロードが完全であることを確認できます。\n• 整合性を確認は、すべてのファイルを空の出力先に展開して、破損したファイルを探します。\n• スクリプト:サイズ、種類、エンジン、エンコーディング、暗号化の有無、誤ったコードやタグ。\n• 認識できないファイルには、拡張子からエンジンを推測した結果が表示されます。\n• 内容がテキストとして読める場合は、テキストとして内容を表示ボタンでページ分割されたプレビュー画面(1ページ50 KB)が開き、ページごとにコピーできます。 | 选择一个压缩包或脚本(VN或RPGM)。\n• 结果上方的横幅：绿色表示正常，黄色表示有警告，红色表示有问题。\n• 压缩包：格式、引擎、文件数、格式匹配、重复名称。压缩包内容可浏览文件，解包此压缩包会直接打开解包界面。\n• 计算校验和会显示CRC32/MD5/SHA-256。把来源网站上的哈希值粘贴到“匹配”栏，即可确认下载是否完整。\n• 检查完整性会把每个文件提取到一个空的输出目标，以找出损坏的文件。\n• 脚本：大小、类型、引擎、编码、是否加密，以及错误的代码或标签。\n• 无法识别的文件会根据扩展名给出引擎的推测。\n• 当内容可作为文本读取时，以文本查看内容按钮会打开分页预览界面(每页50 KB)，可逐页复制。 | 아카이브 또는 스크립트(VN 또는 RPGM) 하나를 선택합니다.\n• 결과 위의 배너: 녹색은 정상, 노란색은 경고, 빨간색은 문제를 뜻합니다.\n• 아카이브: 형식, 엔진, 파일 수, 형식 일치 여부, 중복 이름. 아카이브 내용에서 파일을 둘러볼 수 있고, 이 아카이브 풀기를 누르면 풀기 화면이 바로 열립니다.\n• 체크섬 계산은 CRC32/MD5/SHA-256을 보여 줍니다. 배포 사이트의 해시를 '일치' 입력란에 붙여넣으면 다운로드가 온전한지 확실히 확인할 수 있습니다.\n• 무결성 검사는 모든 파일을 빈 출력 대상에 추출하여 손상된 파일을 찾습니다.\n• 스크립트: 크기, 종류, 엔진, 인코딩, 암호화 여부, 잘못된 코드나 태그.\n• 인식되지 않는 파일은 확장자를 바탕으로 엔진을 추측해 보여 줍니다.\n• 내용이 텍스트로 읽히면 텍스트로 내용 보기 버튼이 페이지 단위 미리 보기 화면(페이지당 50 KB)을 열며, 페이지별로 복사할 수 있습니다.
Pick a translation export (CSV/TXT/JSON) from RPGM or VN. Results: filled and empty entries, control codes that differ from the original, lines longer than the chosen limit, translations equal to the original, and inconsistent translations (same original, different translation). Tap a category to see its entries. | RPGMまたはVNの翻訳エクスポート(CSV/TXT/JSON)を選びます。結果:入力済みと空のエントリ、原文と異なるコントロールコード、指定した上限を超える行、原文と同じ翻訳、一貫性のない翻訳(同じ原文に異なる翻訳)。カテゴリをタップすると、そのエントリが表示されます。 | 选择来自RPGM或VN的翻译导出文件(CSV/TXT/JSON)。结果包括：已填写和为空的条目、与原文不同的控制码、超过所选长度上限的行、与原文相同的译文，以及不一致的翻译(相同原文，不同译文)。点按某个类别即可查看其条目。 | RPGM 또는 VN의 번역 내보내기 파일(CSV/TXT/JSON)을 선택합니다. 결과: 채워진 항목과 빈 항목, 원문과 다른 제어 코드, 지정한 한도보다 긴 줄, 원문과 같은 번역, 일관성 없는 번역(같은 원문, 다른 번역). 카테고리를 탭하면 해당 항목을 볼 수 있습니다.
Only for three features: (1) Online Translation in the Translation Editor (globe icon), (2) online cover search in Game Assets (Auto search / Manual search / cloud icon; sources are VNDB, NextMoe, Steam and Bing), and (3) Check for updates: the app reads the latest release on GitHub (automatically when the app opens if you are online, or via Settings > Check for updates; only the version number and release notes are read, no personal data is sent, and the download opens in your browser). For cover search only the game name is sent to those sites, then the chosen image is downloaded and kept in the app storage. Without internet you can still pick a cover from a file on the device or have it taken from inside the game folder. All unpacking, packing, text export/import, inspection and asset browsing still run offline on your device. Text translated online is sent to the provider you choose (Lingva, Google, DeepL, Gemini, OpenAI, DeepSeek, Claude, Groq or a Custom URL); API keys are stored on the device only. Links in the Source and About menus are opened by your browser. | 次の3つの機能のみです。(1)翻訳エディタのオンライン翻訳(地球儀アイコン)、(2)ゲームアセットのオンラインカバー検索(自動検索/手動検索/雲アイコン。ソースはVNDB、NextMoe、Steam、Bing)、(3)アップデートの確認(アプリを開いたとき、オンラインなら自動で、または 設定 > アップデートを確認 から、GitHub の最新リリースを読み取ります。読み取るのはバージョン番号とリリースノートのみで、個人データは送信されず、ダウンロードはブラウザで開きます)。カバー検索では、ゲーム名だけがそれらのサイトに送信され、選んだ画像がダウンロードされてアプリのストレージに保存されます。インターネットがなくても、端末内のファイルやゲームフォルダ内からカバーを選べます。展開、パック、テキストの書き出し/取り込み、検査、アセットの閲覧は、すべて端末上でオフラインのまま動作します。オンラインで翻訳したテキストは、選んだプロバイダ(Lingva、Google、DeepL、Gemini、OpenAI、DeepSeek、Claude、Groq、またはカスタムURL)に送信されます。APIキーは端末内にのみ保存されます。ソースとアプリ情報メニューのリンクは、ブラウザで開かれます。 | 仅用于三项功能：(1)翻译编辑器中的在线翻译(地球图标)，(2)游戏资源中的在线封面搜索(自动搜索/手动搜索/云图标；来源为VNDB、NextMoe、Steam和Bing)，以及(3)检查更新(应用打开时若已联网会自动读取 GitHub 上的最新版本，也可通过 设置 > 检查更新 手动检查；只读取版本号和发行说明，不发送任何个人数据，下载会在浏览器中打开)。封面搜索只会向这些网站发送游戏名称，然后下载所选图片并保存在应用存储中。没有网络时，仍可从设备上的文件中选择封面，或从游戏文件夹中获取。所有解包、打包、文本导出/导入、检查和资源浏览仍然在你的设备上离线运行。在线翻译的文本会发送给你选择的服务商(Lingva、Google、DeepL、Gemini、OpenAI、DeepSeek、Claude、Groq或自定义URL)；API密钥只保存在设备上。来源和关于菜单中的链接会用浏览器打开。 | 세 가지 기능에만 필요합니다. (1) 번역 편집기의 온라인 번역(지구본 아이콘), (2) 게임 에셋의 온라인 커버 검색(자동 검색/수동 검색/구름 아이콘. 소스는 VNDB, NextMoe, Steam, Bing), (3) 업데이트 확인(앱을 열 때 온라인이면 자동으로, 또는 설정 > 업데이트 확인 에서 GitHub의 최신 릴리스를 읽습니다. 버전 번호와 릴리스 노트만 읽으며 개인 데이터는 전송되지 않고, 다운로드는 브라우저에서 열립니다). 커버 검색에서는 게임 이름만 해당 사이트로 전송되며, 선택한 이미지는 다운로드되어 앱 저장소에 보관됩니다. 인터넷이 없어도 기기의 파일에서 커버를 고르거나 게임 폴더 안에서 가져올 수 있습니다. 풀기, 묶기, 텍스트 내보내기/가져오기, 검사, 에셋 탐색은 모두 기기에서 오프라인으로 실행됩니다. 온라인으로 번역한 텍스트는 선택한 제공업체(Lingva, Google, DeepL, Gemini, OpenAI, DeepSeek, Claude, Groq 또는 사용자 지정 URL)로 전송됩니다. API 키는 기기에만 저장됩니다. 소스 및 정보 메뉴의 링크는 브라우저에서 열립니다.
Names inside the archive use a specific encoding (usually Shift-JIS). Change the Filename encoding option; the file list reloads automatically. | アーカイブ内の名前は特定のエンコーディング(通常はShift-JIS)を使っています。ファイル名のエンコーディングオプションを変更してください。ファイル一覧は自動的に再読み込みされます。 | 压缩包内的名称使用了特定的编码(通常是Shift-JIS)。请更改文件名编码选项；文件列表会自动重新加载。 | 아카이브 안의 이름이 특정 인코딩(보통 Shift-JIS)을 사용합니다. 파일 이름 인코딩 옵션을 바꿔 보세요. 파일 목록이 자동으로 다시 불러와집니다.
Full unpack extracts everything. Select Files lets you tick only certain files or folders, which is faster and saves space. | 全体展開はすべてを展開します。ファイル選択では、必要なファイルやフォルダだけにチェックを付けられるため、より速く、容量も節約できます。 | 完整解包会提取全部内容。选择文件让你只勾选部分文件或文件夹，速度更快，也更节省空间。 | 전체 풀기는 모든 것을 추출합니다. 파일 선택은 필요한 파일이나 폴더만 체크할 수 있어 더 빠르고 공간도 절약됩니다.
Codes like \C[2], \N[1] or script tags must stay in the translation so colours, names and pauses remain correct. The editor warns when they differ from the original. | \C[2]、\N[1]などのコードやスクリプトタグは、色、名前、ウェイトが正しく保たれるよう、翻訳にもそのまま残す必要があります。原文と異なる場合は、エディタが警告します。 | \C[2]、\N[1]之类的代码或脚本标签必须保留在译文中，这样颜色、名字和停顿才能保持正确。当它们与原文不同时，编辑器会发出警告。 | \C[2], \N[1] 같은 코드나 스크립트 태그는 색상, 이름, 일시 정지가 올바르게 유지되도록 번역문에도 그대로 남아 있어야 합니다. 원문과 다르면 편집기가 경고합니다.
Check extracted files (after Unpack) compares the output with the archive: size, and the checksum when the archive stores one (XP3), or a re-extraction in memory for other formats. Check packing integrity (after Pack) reads the new archive back and compares each file with the source folder. | 展開したファイルを確認(展開後)は、出力をアーカイブと比較します。サイズを比べ、アーカイブがチェックサムを保存している場合(XP3)はそれも比べ、それ以外の形式ではメモリ上で再展開して比較します。パックの整合性を確認(パック後)は、作成したアーカイブを読み戻し、各ファイルを元のフォルダと比較します。 | 检查提取的文件(解包后)会将输出与压缩包进行比较：比较大小；如果压缩包保存了校验和(XP3)，则比较校验和；其他格式则在内存中重新提取比对。检查打包完整性(打包后)会回读新的压缩包，并将每个文件与源文件夹进行比较。 | 추출된 파일 확인(풀기 후)은 출력물을 아카이브와 비교합니다. 크기를 비교하고, 아카이브가 체크섬을 저장하는 경우(XP3)에는 체크섬도 비교하며, 그 밖의 형식은 메모리에서 다시 추출하여 비교합니다. 묶기 무결성 확인(묶기 후)은 새 아카이브를 다시 읽어 각 파일을 원본 폴더와 비교합니다.
No. Results go to the output folder; if a file with the same name already exists there, the old copy is kept as .bak. The Plugin.js Editor works the same way. Copy the result into the game folder yourself when you are sure. | いいえ。結果は出力フォルダに保存され、同じ名前のファイルがすでにある場合、古いものは.bakとして残ります。Plugin.jsエディタも同様に動作します。問題がないと確認できたら、結果を自分でゲームフォルダにコピーしてください。 | 不会。结果会保存到输出文件夹；如果那里已有同名文件，旧文件会保留为.bak。Plugin.js编辑器的做法相同。确认无误后，请自行把结果复制到游戏文件夹。 | 아니요. 결과는 출력 폴더에 저장되며, 같은 이름의 파일이 이미 있으면 이전 파일은 .bak으로 보관됩니다. Plugin.js 편집기도 같은 방식으로 동작합니다. 문제가 없다고 확신하면 결과를 직접 게임 폴더에 복사하세요.
What does the "too long" warning in Translation Scan mean? | 翻訳スキャンの「長すぎる」という警告は何を意味しますか? | 翻译扫描中的“过长”警告是什么意思？ | 번역 스캔의 '너무 김' 경고는 무엇을 의미하나요?
A script check says "may be wrong". Is it broken? | スクリプトのチェックで「誤りの可能性があります」と表示されました。壊れているのですか? | 脚本检查提示“可能有误”。是损坏了吗？ | 스크립트 검사에서 '오류일 수 있음'이라고 나옵니다. 망가진 건가요?
Is it OK to unpack copyrighted games? | 著作権のあるゲームを展開しても問題ありませんか? | 解包受版权保护的游戏可以吗？ | 저작권이 있는 게임을 풀어도 괜찮은가요?
Archive format not recognised | アーカイブ形式が認識されません | 无法识别压缩包格式 | 아카이브 형식이 인식되지 않음
Extracted file names are garbled | 展開したファイル名が文字化けします | 提取的文件名是乱码 | 추출한 파일 이름이 깨짐
Import Text changes nothing | テキストの取り込みで何も変わりません | 导入文本没有任何变化 | 텍스트 가져오기를 해도 아무것도 바뀌지 않음
Cannot write files or the output folder is unusable | ファイルを書き込めない、または出力フォルダが使えません | 无法写入文件或输出文件夹不可用 | 파일을 쓸 수 없거나 출력 폴더를 사용할 수 없음
A script is reported to have wrong quotes or tags | スクリプトに誤った引用符やタグがあると報告されます | 脚本被报告存在错误的引号或标签 | 스크립트에 잘못된 따옴표나 태그가 있다고 보고됨
"""

    const val T6 = """
1. On the Game Tools tab choose RPGM Tools (RPG Maker) or VN Tools (visual novels). The Support Tools tab holds the Translation Editor, Text Editor, File & Folder Inspector, File Toolkit and Key Finder; the Settings tab holds settings, Guide, Source and About.\n2. Pick a file or folder with the upload card (the Android file picker).\n3. Pick an output folder, then press the process button.\n4. Watch progress and the log on the same screen; the result is in the output folder. | 1. ゲームツールタブで RPGMツール（RPG Maker）または VNツール（ビジュアルノベル）を選びます。サポートツールタブには、翻訳エディター、テキストエディター、ファイル・フォルダー検査、ファイルツールキット、キーファインダーがあります。設定タブには、各種設定、ガイド、ソース、アプリ情報があります。\n2. アップロードカード（Android のファイルピッカー）でファイルまたはフォルダーを選びます。\n3. 出力フォルダーを選び、処理ボタンを押します。\n4. 同じ画面で進行状況とログを確認できます。結果は出力フォルダーに保存されます。 | 1. 在游戏工具标签页中选择 RPGM 工具（RPG Maker）或 VN 工具（视觉小说）。辅助工具标签页包含翻译编辑器、文本编辑器、文件与文件夹检查器、文件工具箱和密钥查找器；设置标签页包含各项设置、指南、来源和关于。\n2. 通过上传卡片（Android 文件选择器）选择文件或文件夹。\n3. 选择输出文件夹，然后点击处理按钮。\n4. 在同一界面查看进度和日志，结果会保存在输出文件夹中。 | 1. 게임 도구 탭에서 RPGM 도구(RPG Maker) 또는 VN 도구(비주얼 노벨)를 선택합니다. 지원 도구 탭에는 번역 편집기, 텍스트 편집기, 파일 및 폴더 검사기, 파일 툴킷, 키 파인더가 있고, 설정 탭에는 각종 설정, 가이드, 출처, 정보가 있습니다.\n2. 업로드 카드(Android 파일 선택기)로 파일 또는 폴더를 선택합니다.\n3. 출력 폴더를 선택한 다음 처리 버튼을 누릅니다.\n4. 같은 화면에서 진행 상황과 로그를 확인할 수 있으며, 결과는 출력 폴더에 저장됩니다.
Renames files and folders whose names contain special characters (non-Latin, optionally spaces and special marks) to safe names and updates the game files that refer to them (json, js, html, ks, rpy, etc.). Useful when porting a game to APK because APK builders often fail on non-Latin names. Pick the Source Folder, set the File scope (all files with special characters, including RPG Maker encrypted files, or only media assets) and the New name style (ASCII part kept), press Scan and Preview, then Rename and Update References. The optional Backup Folder keeps original copies of edited text files; every change is recorded in rename_mapping.json and can be reverted with Restore Original Names. There is also a Build Readiness Report (problem names, names clashing by letter case, formats often unsupported on Android) and a Fix reference letter case option. Scan, Apply and Restore run in the background: you can leave the screen, and with Background Processing on you get progress and completion notifications. | 特殊文字（ラテン文字以外、必要に応じてスペースや特殊記号）を含むファイル名やフォルダー名を安全な名前に変更し、それらを参照しているゲームファイル（json、js、html、ks、rpy など）も更新します。APK ビルダーはラテン文字以外の名前で失敗することが多いため、ゲームを APK に移植するときに便利です。ソースフォルダーを選び、ファイル範囲（RPG Maker の暗号化ファイルを含む特殊文字を含むすべてのファイル、またはメディアアセットのみ）と新しい名前のスタイル（ASCII 部分を維持）を設定し、スキャンとプレビューを押してから、名前変更と参照の更新を押します。任意のバックアップフォルダーには、編集したテキストファイルの元のコピーが保存されます。すべての変更は rename_mapping.json に記録され、元の名前に戻すで元に戻せます。ビルド準備レポート（問題のある名前、大文字小文字だけが異なる名前の衝突、Android で非対応のことが多い形式）と、参照の大文字小文字を修正するオプションもあります。スキャン、適用、復元はバックグラウンドで実行されるため、画面を離れても問題ありません。バックグラウンド処理をオンにしておくと、進行状況と完了の通知が届きます。 | 将名称中含有特殊字符（非拉丁字符，也可包括空格和特殊符号）的文件和文件夹重命名为安全名称，并更新引用它们的游戏文件（json、js、html、ks、rpy 等）。由于 APK 打包工具经常无法处理非拉丁字符的名称，因此在将游戏移植为 APK 时很有用。选择源文件夹，设置文件范围（所有含特殊字符的文件，包括 RPG Maker 加密文件，或仅媒体资源）和新名称样式（保留 ASCII 部分），点击扫描并预览，然后点击重命名并更新引用。可选的备份文件夹会保存被编辑文本文件的原始副本；所有更改都会记录在 rename_mapping.json 中，可通过恢复原名撤销。此外还有打包就绪报告（问题名称、仅大小写不同而冲突的名称、Android 上常不支持的格式）以及修正引用大小写选项。扫描、应用和恢复都在后台运行：你可以离开此界面，开启后台处理后会收到进度和完成通知。 | 이름에 특수 문자(라틴 문자가 아닌 문자, 필요에 따라 공백과 특수 기호)가 포함된 파일과 폴더를 안전한 이름으로 바꾸고, 이를 참조하는 게임 파일(json, js, html, ks, rpy 등)도 함께 업데이트합니다. APK 빌더는 라틴 문자가 아닌 이름에서 실패하는 경우가 많기 때문에 게임을 APK로 이식할 때 유용합니다. 소스 폴더를 선택하고, 파일 범위(RPG Maker 암호화 파일을 포함해 특수 문자가 있는 모든 파일, 또는 미디어 에셋만)와 새 이름 스타일(ASCII 부분 유지)을 설정한 뒤 스캔 및 미리보기를 누르고, 이름 변경 및 참조 업데이트를 누릅니다. 선택 사항인 백업 폴더에는 수정된 텍스트 파일의 원본 사본이 보관됩니다. 모든 변경 내용은 rename_mapping.json에 기록되며 원래 이름 복원으로 되돌릴 수 있습니다. 빌드 준비 보고서(문제가 있는 이름, 대소문자만 달라 충돌하는 이름, Android에서 지원되지 않는 경우가 많은 형식)와 참조 대소문자 수정 옵션도 있습니다. 스캔, 적용, 복원은 백그라운드에서 실행되므로 화면을 벗어나도 되며, 백그라운드 처리를 켜 두면 진행 상황과 완료 알림을 받을 수 있습니다.
Support Tools > File & Folder Inspector > Hex Viewer | サポートツール > ファイル・フォルダー検査 > 16進ビューア | 辅助工具 > 文件与文件夹检查器 > 十六进制查看器 | 지원 도구 > 파일 및 폴더 검사기 > 헥스 뷰어
Support Tools > File Toolkit > File Joiner | サポートツール > ファイルツールキット > ファイル結合 | 辅助工具 > 文件工具箱 > 文件合并 | 지원 도구 > 파일 툴킷 > 파일 병합
VN Tools > Script Tools | VNツール > スクリプトツール | VN 工具 > 脚本工具 | VN 도구 > 스크립트 도구
RPGM Tools > Translation | RPGMツール > 翻訳 | RPGM 工具 > 翻译 | RPGM 도구 > 번역
File & Folder Inspector > Folder Inspection | ファイル・フォルダー検査 > フォルダー検査 | 文件与文件夹检查器 > 文件夹检查 | 파일 및 폴더 검사기 > 폴더 검사
How to Use, Q&A and Troubleshooting. The Source (references and their links) and About menus are in the Settings tab. The About menu has contact, donation, Report a Problem (an email with app and device info filled in, last log optional), and Licences and Thanks. | 使い方、Q&A、トラブルシューティングがあります。ソース（参考資料とそのリンク）とアプリ情報メニューは設定タブにあります。アプリ情報メニューには、連絡先、寄付、問題を報告（アプリとデバイスの情報が入力済みのメールで、最新のログは任意）、ライセンスと謝辞があります。 | 包含使用方法、问答和故障排除。来源（参考资料及其链接）和关于菜单位于设置标签页中。关于菜单包含联系方式、捐赠、报告问题（会生成已填入应用和设备信息的邮件，最近的日志为可选项）以及许可和致谢。 | 사용 방법, Q&A, 문제 해결이 있습니다. 출처(참고 자료와 링크)와 정보 메뉴는 설정 탭에 있습니다. 정보 메뉴에는 연락처, 후원, 문제 신고(앱과 기기 정보가 미리 입력된 이메일이며 최근 로그는 선택 사항), 라이선스 및 감사의 말이 있습니다.
Why are some developer names in the Engine List? | エンジン一覧に開発元の名前が表示されるのはなぜですか？ | 为什么引擎列表中会出现一些开发商名称？ | 엔진 목록에 개발사 이름이 표시되는 이유는 무엇인가요?
How do I get the key for Siglus Gameexe.dat? | Siglus Gameexe.dat のキーはどうやって取得しますか？ | 如何获取 Siglus Gameexe.dat 的密钥？ | Siglus Gameexe.dat의 키는 어떻게 얻나요?
How do I translate an RPGM game? | RPGM ゲームを翻訳するにはどうしますか？ | 如何翻译 RPGM 游戏？ | RPGM 게임은 어떻게 번역하나요?
What is the File & Folder Inspector for and which tool should I use? | ファイル・フォルダー検査は何のためのもので、どのツールを使えばよいですか？ | 文件与文件夹检查器有什么用，应该使用哪个工具？ | 파일 및 폴더 검사기는 무엇에 쓰는 것이며 어떤 도구를 사용해야 하나요?
Folder Inspection stops at 5000 files, how do I continue? | フォルダー検査が 5000 ファイルで止まります。続けるにはどうしますか？ | 文件夹检查在 5000 个文件处停止，如何继续？ | 폴더 검사가 5000개 파일에서 멈춥니다. 어떻게 계속하나요?
Why does a @default value not change the game? | @default の値を変えてもゲームに反映されないのはなぜですか？ | 为什么修改 @default 的值后游戏没有变化？ | @default 값을 바꿔도 게임에 반영되지 않는 이유는 무엇인가요?
Some translation lines are longer than the limit you chose (control codes are not counted), so they may be cut off in the game dialog box. Adjust them with auto wrap in the Translation Editor. | 一部の翻訳行が、選択した上限より長くなっています（制御コードは数えません）。そのため、ゲームのメッセージウィンドウで途切れる可能性があります。翻訳エディターの自動折り返しで調整してください。 | 部分翻译行超出了你所选的长度上限（控制代码不计入），因此在游戏对话框中可能会被截断。请使用翻译编辑器中的自动换行进行调整。 | 일부 번역 줄이 선택한 제한보다 깁니다(제어 코드는 포함되지 않음). 그래서 게임 대화 상자에서 잘릴 수 있습니다. 번역 편집기의 자동 줄바꿈으로 조정하세요.
Not necessarily. Script checks are heuristic (e.g. unpaired quotes, incomplete if/endif tags). Treat them as warnings to verify manually. | 必ずしもそうではありません。スクリプトのチェックはヒューリスティックです（例：対応していない引用符、不完全な if/endif タグ）。警告として扱い、手動で確認してください。 | 不一定。脚本检查是启发式的（例如引号不成对、if/endif 标签不完整）。请将其视为警告，并手动核实。 | 꼭 그렇지는 않습니다. 스크립트 검사는 휴리스틱 방식입니다(예: 짝이 맞지 않는 따옴표, 불완전한 if/endif 태그). 경고로 받아들이고 직접 확인하세요.
Only use it on games you own, for personal purposes such as translation or modding, and follow the game creator's rules. | ご自身が所有するゲームに対してのみ、翻訳や改造などの個人的な目的で使用し、ゲーム制作者のルールに従ってください。 | 请仅对你拥有的游戏使用，且仅用于翻译或修改等个人用途，并遵守游戏作者的规定。 | 본인이 소유한 게임에만 사용하고, 번역이나 모딩 같은 개인적인 용도로만 사용하며, 게임 제작자의 규칙을 따르세요.
• Try File & Folder Inspector > File Inspection to see the engine guessed from the extension.\n• If you know the engine, open it via VN Tools > Engine List.\n• The archive may use game-specific encryption or an unsupported format version. | • ファイル・フォルダー検査 > ファイル検査 で、拡張子から推測されたエンジンを確認してください。\n• エンジンが分かっている場合は、VNツール > エンジン一覧 から開いてください。\n• アーカイブがゲーム固有の暗号化や、未対応のフォーマットバージョンを使っている可能性があります。 | • 尝试使用 文件与文件夹检查器 > 文件检查，查看根据扩展名推测出的引擎。\n• 如果你知道引擎，请通过 VN 工具 > 引擎列表 打开。\n• 该压缩包可能使用了游戏专用加密，或是不受支持的格式版本。 | • 파일 및 폴더 검사기 > 파일 검사에서 확장자로 추정된 엔진을 확인해 보세요.\n• 엔진을 알고 있다면 VN 도구 > 엔진 목록에서 여세요.\n• 아카이브가 게임 전용 암호화를 사용하거나 지원되지 않는 형식 버전일 수 있습니다.
Change the Filename encoding option (Shift-JIS, UTF-8, GBK, Big5, EUC-KR). The list reloads automatically. | ファイル名のエンコード設定（Shift-JIS、UTF-8、GBK、Big5、EUC-KR）を変更してください。リストは自動的に再読み込みされます。 | 更改文件名编码选项（Shift-JIS、UTF-8、GBK、Big5、EUC-KR）。列表会自动重新加载。 | 파일 이름 인코딩 옵션(Shift-JIS, UTF-8, GBK, Big5, EUC-KR)을 변경하세요. 목록이 자동으로 다시 로드됩니다.
Choose the same data folder you exported from, do not edit the file and path columns, and make sure the translation column is filled. Check the entry counts with Translation Scan. | エクスポートしたときと同じデータフォルダーを選び、ファイル列とパス列は編集せず、翻訳列が入力されていることを確認してください。エントリー数は翻訳スキャンで確認できます。 | 选择与导出时相同的数据文件夹，不要编辑文件列和路径列，并确保翻译列已填写。可以使用翻译扫描检查条目数量。 | 내보낼 때와 같은 데이터 폴더를 선택하고, 파일 열과 경로 열은 수정하지 말며, 번역 열이 채워져 있는지 확인하세요. 항목 수는 번역 스캔으로 확인할 수 있습니다.
Pick the output folder again with the Android folder picker and grant access. Avoid system folders or restricted SD cards; try a folder in internal storage. | Android のフォルダーピッカーで出力フォルダーをもう一度選び、アクセスを許可してください。システムフォルダーや制限のある SD カードは避け、内部ストレージ内のフォルダーを試してください。 | 使用 Android 文件夹选择器重新选择输出文件夹并授予访问权限。避免使用系统文件夹或受限的 SD 卡，请尝试内部存储中的文件夹。 | Android 폴더 선택기로 출력 폴더를 다시 선택하고 접근 권한을 허용하세요. 시스템 폴더나 제한된 SD 카드는 피하고 내부 저장소의 폴더를 사용해 보세요.
That is a heuristic warning, not a certainty. Open the mentioned line and check it manually; in translated scripts make sure quotes and tags stay paired. | これは確実なものではなく、ヒューリスティックによる警告です。該当する行を開いて手動で確認してください。翻訳済みスクリプトでは、引用符とタグの対応が保たれていることを確認してください。 | 这是启发式警告，并不一定是错误。请打开所提到的那一行并手动检查；在已翻译的脚本中，请确保引号和标签保持成对。 | 이것은 확정이 아니라 휴리스틱 경고입니다. 해당 줄을 열어 직접 확인하세요. 번역된 스크립트에서는 따옴표와 태그의 짝이 유지되어야 합니다.
VN Tools > Unpack Archive | VNツール > アーカイブ展開 | VN 工具 > 解包压缩包 | VN 도구 > 아카이브 풀기
Support Tools > Media Asset Converter | サポートツール > メディアアセット変換 | 辅助工具 > 媒体资源转换器 | 지원 도구 > 미디어 에셋 변환기
Views raw file content by offset.\n• Pick a file; content is shown 128 rows per page with offset, hex and ASCII columns (8 or 16 bytes per row). The go-to offset (hex) field with Go, the search mode and box, and the Find button sit above the content; page navigation « ‹ › » (first, back, next, last) is below the Find button and below the content.\n• Search: type text (UTF-8 or Shift-JIS) or hex bytes (e.g. 4D 5A 90). Find next continues from the previous hit and shows the hit on the first row. | ファイルの生データをオフセット単位で表示します。\n• ファイルを選ぶと、内容が1ページ128行で表示されます（オフセット、16進、ASCII の列。1行あたり8バイトまたは16バイト）。移動先オフセット（16進）欄と移動ボタン、検索モードと検索ボックス、検索ボタンは内容の上にあり、ページ移動 « ‹ › »（最初、前へ、次へ、最後）は検索ボタンの下と内容の下にあります。\n• 検索：テキスト（UTF-8 または Shift-JIS）または16進バイト列（例：4D 5A 90）を入力します。次を検索は前回の一致位置から続けて検索し、一致した箇所を先頭行に表示します。 | 按偏移量查看文件的原始内容。\n• 选择文件后，内容按每页 128 行显示，包含偏移量、十六进制和 ASCII 列（每行 8 或 16 字节）。跳转偏移量（十六进制）输入框及跳转按钮、搜索模式和搜索框、查找按钮位于内容上方；翻页按钮 « ‹ › »（首页、上一页、下一页、末页）位于查找按钮下方和内容下方。\n• 搜索：输入文本（UTF-8 或 Shift-JIS）或十六进制字节（例如 4D 5A 90）。查找下一个会从上一个匹配处继续，并将匹配项显示在第一行。 | 파일의 원본 내용을 오프셋 기준으로 보여 줍니다.\n• 파일을 선택하면 내용이 페이지당 128행으로 표시되며 오프셋, 헥스, ASCII 열이 있습니다(행당 8바이트 또는 16바이트). 이동할 오프셋(헥스) 입력란과 이동 버튼, 검색 모드와 검색 상자, 찾기 버튼은 내용 위쪽에 있고, 페이지 이동 « ‹ › »(처음, 이전, 다음, 마지막)는 찾기 버튼 아래와 내용 아래에 있습니다.\n• 검색: 텍스트(UTF-8 또는 Shift-JIS)나 헥스 바이트(예: 4D 5A 90)를 입력합니다. 다음 찾기는 이전 검색 결과에서 이어서 찾고, 찾은 위치를 첫 번째 행에 표시합니다.
The reverse of File Splitter: joins numbered parts (.001, .002, etc.) back into one file.\n• Pick parts manually (long-press a file in the file picker to select several), or pick a folder: every numbered part set inside is detected automatically (one level) and can be joined in one go.\n• The order follows the number at the end of the name, not the order you picked them. The app checks that the parts belong to one file, have no duplicate numbers and no missing numbers; if something is wrong the message is shown and the join button stays disabled.\n• If a .sha256 file is available (picked together with the parts, or found in the folder), the result is verified automatically and the outcome is shown when done.\n• The result is saved to the Output Folder using the parts' base name (the name can be changed for a manual pick). | ファイル分割の逆の操作で、番号付きのパーツ（.001、.002 など）を1つのファイルに結合します。\n• パーツを手動で選ぶか（ファイルピッカーでファイルを長押しすると複数選択できます）、フォルダーを選びます。フォルダー内の番号付きパーツのセットはすべて自動的に検出され（1階層のみ）、まとめて結合できます。\n• 順序は選んだ順ではなく、名前の末尾の番号に従います。アプリは、パーツが同じファイルのものであること、番号の重複や欠番がないことを確認します。問題があるとメッセージが表示され、結合ボタンは無効のままになります。\n• .sha256 ファイルがある場合（パーツと一緒に選んだ、またはフォルダー内で見つかった場合）、結果は自動的に検証され、完了時に結果が表示されます。\n• 結果は、パーツの基本名を使って出力フォルダーに保存されます（手動で選んだ場合は名前を変更できます）。 | 这是文件拆分的逆操作：将带编号的分卷（.001、.002 等）合并回一个文件。\n• 可手动选择分卷（在文件选择器中长按文件可多选），也可选择文件夹：其中所有带编号的分卷组会被自动识别（仅一层），并可一次性合并。\n• 顺序依据名称末尾的编号，而不是你选择的顺序。应用会检查这些分卷是否属于同一个文件、是否有重复编号或缺失编号；如有问题会显示提示，合并按钮保持禁用。\n• 如果存在 .sha256 文件（与分卷一起选择，或在文件夹中找到），会自动校验结果，并在完成时显示校验结果。\n• 结果会以分卷的基本名称保存到输出文件夹（手动选择时可以更改名称）。 | 파일 분할의 반대 기능으로, 번호가 붙은 조각(.001, .002 등)을 하나의 파일로 합칩니다.\n• 조각을 직접 선택하거나(파일 선택기에서 파일을 길게 누르면 여러 개를 선택할 수 있습니다) 폴더를 선택합니다. 폴더 안의 번호가 붙은 조각 묶음이 모두 자동으로 감지되며(한 단계만) 한 번에 합칠 수 있습니다.\n• 순서는 선택한 순서가 아니라 이름 끝의 번호를 따릅니다. 앱은 조각들이 하나의 파일에 속하는지, 중복된 번호나 빠진 번호가 없는지 확인하며, 문제가 있으면 메시지가 표시되고 합치기 버튼은 비활성 상태로 유지됩니다.\n• .sha256 파일이 있으면(조각과 함께 선택했거나 폴더에서 발견된 경우) 결과가 자동으로 검증되고 완료 시 결과가 표시됩니다.\n• 결과는 조각의 기본 이름으로 출력 폴더에 저장됩니다(직접 선택한 경우 이름을 바꿀 수 있습니다).
Works on scripts; the type is detected per file (.rpy, .ks, .s, .cst, .dat Siglus, .bin Escu:de, .hcb, .ws2, .mes (Silky/Circus), BGI, .csx EntisGLS, .bin NeXAS, .txt).\n• Export Script Text: collects dialogue and choices from all scripts in a folder into one CSV, TXT or JSON file.\n• Import Script Text: writes translations back into the scripts.\n• Script Contents List: writes every file name inside an archive to a text file.\nEngine-specific tools (e.g. rpyc → rpy, nscript.dat decode) are under Engine List.\n• Export Script Text also defaults to TXT and shows a Translate text button in its result. | スクリプトを扱います。種類はファイルごとに検出されます（.rpy、.ks、.s、.cst、.dat Siglus、.bin Escu:de、.hcb、.ws2、.mes（Silky/Circus）、BGI、.csx EntisGLS、.bin NeXAS、.txt）。\n• スクリプトテキストをエクスポート：フォルダー内のすべてのスクリプトから台詞と選択肢を集めて、1つの CSV、TXT、JSON ファイルにまとめます。\n• スクリプトテキストをインポート：翻訳をスクリプトに書き戻します。\n• スクリプト内容リスト：アーカイブ内のすべてのファイル名をテキストファイルに書き出します。\nエンジン固有のツール（例：rpyc → rpy、nscript.dat のデコード）はエンジン一覧にあります。\n• スクリプトテキストをエクスポートも初期設定は TXT で、結果画面に「テキストを翻訳」ボタンが表示されます。 | 用于处理脚本，类型按文件自动识别（.rpy、.ks、.s、.cst、.dat Siglus、.bin Escu:de、.hcb、.ws2、.mes（Silky/Circus）、BGI、.csx EntisGLS、.bin NeXAS、.txt）。\n• 导出脚本文本：将文件夹中所有脚本的对话和选项收集到一个 CSV、TXT 或 JSON 文件中。\n• 导入脚本文本：将翻译写回脚本。\n• 脚本内容列表：将压缩包内所有文件名写入一个文本文件。\n特定引擎的工具（例如 rpyc → rpy、nscript.dat 解码）位于引擎列表中。\n• 导出脚本文本的默认格式同样是 TXT，完成后结果页会显示翻译文本按钮。 | 스크립트를 다룹니다. 형식은 파일마다 감지됩니다(.rpy, .ks, .s, .cst, .dat Siglus, .bin Escu:de, .hcb, .ws2, .mes(Silky/Circus), BGI, .csx EntisGLS, .bin NeXAS, .txt).\n• 스크립트 텍스트 내보내기: 폴더의 모든 스크립트에서 대사와 선택지를 모아 하나의 CSV, TXT 또는 JSON 파일로 만듭니다.\n• 스크립트 텍스트 가져오기: 번역을 스크립트에 다시 씁니다.\n• 스크립트 내용 목록: 아카이브 안의 모든 파일 이름을 텍스트 파일로 저장합니다.\n엔진 전용 도구(예: rpyc → rpy, nscript.dat 디코드)는 엔진 목록에 있습니다.\n• 스크립트 텍스트 내보내기도 기본값은 TXT이며, 결과 화면에 텍스트 번역 버튼이 표시됩니다.
• Export Text: collects dialogue and names from data/*.json into one file (CSV, TXT or JSON).\n• Import Text: writes translations back. Choose the same data folder you exported from, or the data folder itself to overwrite.\n• The default export format is TXT (CSV or JSON can be chosen). When Export Text finishes, the Translate text button opens the Translation Editor with the exported file already loaded. | • テキストをエクスポート：data/*.json から台詞と名前を集めて、1つのファイル（CSV、TXT、JSON）にまとめます。\n• テキストをインポート：翻訳を書き戻します。エクスポートしたときと同じデータフォルダーを選ぶか、上書きする場合はデータフォルダーそのものを選んでください。\n• エクスポート形式の初期設定は TXT です（CSV または JSON も選べます）。テキストをエクスポートが完了すると、「テキストを翻訳」ボタンから、エクスポートしたファイルが読み込み済みの翻訳エディターが開きます。 | • 导出文本：将 data/*.json 中的对话和名称收集到一个文件（CSV、TXT 或 JSON）中。\n• 导入文本：将翻译写回。请选择与导出时相同的数据文件夹，或选择数据文件夹本身以覆盖。\n• 默认导出格式为 TXT（也可选择 CSV 或 JSON）。导出文本完成后，点击翻译文本按钮会打开翻译编辑器，并已载入导出的文件。 | • 텍스트 내보내기: data/*.json에서 대사와 이름을 모아 하나의 파일(CSV, TXT 또는 JSON)로 만듭니다.\n• 텍스트 가져오기: 번역을 다시 씁니다. 내보낼 때 사용한 것과 같은 데이터 폴더를 선택하거나, 덮어쓰려면 데이터 폴더 자체를 선택하세요.\n• 기본 내보내기 형식은 TXT입니다(CSV나 JSON도 선택할 수 있습니다). 텍스트 내보내기가 끝나면 텍스트 번역 버튼으로 내보낸 파일이 이미 불러와진 번역 편집기를 열 수 있습니다.
Support Tools tab > Translation Editor. Opens an export (CSV/TXT/JSON) from RPGM or VN so you can translate inside the app.\n• All / Empty / Filled filter, search and jump to the next empty field.\n• Each translation row (Original Text and the translation field) sits on its own label background, so rows are easy to tell apart.\n• Editor Settings: first letter, auto wrap, replace words. Glossary and auto-fill identical entries.\n• Undo bulk changes (up to 10 steps). A warning shows when control codes differ from the original.\n• Save back in the same format.\n• Globe icon = Online Translation (full page): Translation Service (Lingva Translate Free with no API key, or Use API Key: Google, DeepL, Gemini, OpenAI, DeepSeek, Claude, Groq, Custom; the model is picked from a dropdown and can be loaded from your account), Translation Languages, Translation Rows (empty fields / this page / all rows) and its own glossary. Parts without letters (sound effects/expressions) are filled with the Original Text when that option is on. Control codes are protected automatically; rows that lose a code are skipped and can be retried with "Retry failed". LLM providers get a language style, context notes and an option to send the 3 previous rows as context. There is also Test connection, parallel requests, a result cache, auto line wrap and an automatic glossary generator. In the row list, the "Online" filter shows results you have not edited yet. Needs internet. | サポートツールタブ > 翻訳エディター。RPGM または VN からエクスポートしたファイル（CSV/TXT/JSON）を開き、アプリ内で翻訳できます。\n• すべて／空／入力済みのフィルター、検索、次の空欄へのジャンプ。\n• 各翻訳行（原文と翻訳欄）は専用のラベル背景の上に表示され、行を見分けやすくなっています。\n• エディター設定：先頭の文字、自動折り返し、単語の置換。用語集と、同一エントリーの自動入力。\n• 一括変更の取り消し（最大10回）。制御コードが元の内容と異なる場合は警告が表示されます。\n• 同じ形式で保存し直せます。\n• 地球儀アイコン＝オンライン翻訳（全画面）：翻訳サービス（API キー不要の Lingva Translate 無料版、または API キーを使用：Google、DeepL、Gemini、OpenAI、DeepSeek、Claude、Groq、カスタム。モデルはドロップダウンから選び、アカウントから読み込むこともできます）、翻訳言語、翻訳行（空欄／このページ／すべての行）、専用の用語集があります。文字を含まない部分（効果音や表情など）は、そのオプションがオンの場合、原文で埋められます。制御コードは自動的に保護され、コードが失われた行はスキップされ、「失敗分を再試行」でやり直せます。LLM プロバイダーでは、言語スタイル、文脈メモ、直前の3行を文脈として送るオプションを使えます。接続テスト、並列リクエスト、結果キャッシュ、自動行折り返し、自動用語集生成もあります。行リストの「オンライン」フィルターは、まだ編集していない翻訳結果を表示します。インターネット接続が必要です。 | 辅助工具标签页 > 翻译编辑器。可打开来自 RPGM 或 VN 的导出文件（CSV/TXT/JSON），让你在应用内直接翻译。\n• 全部／空白／已填写筛选、搜索，以及跳转到下一个空白项。\n• 每一行翻译（原文和翻译栏）都显示在独立的标签背景上，便于区分各行。\n• 编辑器设置：首字母、自动换行、替换词语。术语表和自动填充相同条目。\n• 撤销批量更改（最多 10 步）。当控制代码与原文不一致时会显示警告。\n• 以相同格式保存回去。\n• 地球图标 = 在线翻译（整页）：翻译服务（无需 API 密钥的 Lingva Translate 免费版，或使用 API 密钥：Google、DeepL、Gemini、OpenAI、DeepSeek、Claude、Groq、自定义；模型从下拉列表中选择，也可从你的账号加载）、翻译语言、翻译行（空白项／本页／所有行），以及独立的术语表。不含文字的部分（音效／表情）在开启相应选项时会用原文填充。控制代码会被自动保护；丢失代码的行会被跳过，可通过“重试失败项”再次尝试。对于 LLM 提供商，可设置语言风格、上下文备注，以及发送前 3 行作为上下文的选项。此外还有测试连接、并行请求、结果缓存、自动换行和自动术语表生成器。在行列表中，“在线”筛选会显示你尚未编辑的结果。需要联网。 | 지원 도구 탭 > 번역 편집기. RPGM 또는 VN에서 내보낸 파일(CSV/TXT/JSON)을 열어 앱 안에서 번역할 수 있습니다.\n• 전체/비어 있음/입력됨 필터, 검색, 다음 빈 칸으로 이동.\n• 각 번역 행(원문과 번역 칸)은 별도의 라벨 배경 위에 표시되어 행을 쉽게 구분할 수 있습니다.\n• 편집기 설정: 첫 글자, 자동 줄바꿈, 단어 바꾸기. 용어집과 동일 항목 자동 채우기.\n• 일괄 변경 되돌리기(최대 10단계). 제어 코드가 원본과 다르면 경고가 표시됩니다.\n• 같은 형식으로 다시 저장합니다.\n• 지구본 아이콘 = 온라인 번역(전체 화면): 번역 서비스(API 키가 필요 없는 Lingva Translate 무료 버전, 또는 API 키 사용: Google, DeepL, Gemini, OpenAI, DeepSeek, Claude, Groq, 사용자 지정; 모델은 드롭다운에서 선택하며 계정에서 불러올 수도 있습니다), 번역 언어, 번역 행(빈 칸/이 페이지/모든 행), 별도의 용어집이 있습니다. 글자가 없는 부분(효과음/표정)은 해당 옵션이 켜져 있으면 원문으로 채워집니다. 제어 코드는 자동으로 보호되며, 코드가 사라진 행은 건너뛰고 "실패 항목 다시 시도"로 다시 시도할 수 있습니다. LLM 제공업체에는 언어 스타일, 문맥 메모, 이전 3행을 문맥으로 보내는 옵션이 제공됩니다. 연결 테스트, 병렬 요청, 결과 캐시, 자동 줄바꿈, 자동 용어집 생성기도 있습니다. 행 목록에서 "온라인" 필터는 아직 편집하지 않은 결과를 보여 줍니다. 인터넷이 필요합니다.
Pick a game folder. Every archive and script inside is checked in turn (index and file start only, so it is fast; plain images, audio and video are skipped).\n• The list is sorted with problems first. Filters: All, !, ✕, ✓.\n• Tap a file for its full result; Back returns to the list.\n• Export .txt saves a summary of the whole folder. | ゲームフォルダーを選びます。中にあるすべてのアーカイブとスクリプトが順番にチェックされます（インデックスとファイルの先頭部分のみなので高速です。通常の画像、音声、動画はスキップされます）。\n• リストは問題のあるものが先頭になるよう並べ替えられます。フィルター：すべて、!、✕、✓。\n• ファイルをタップすると詳細な結果が表示され、戻るでリストに戻ります。\n• .txt をエクスポートで、フォルダー全体の概要を保存します。 | 选择游戏文件夹。其中的每个压缩包和脚本会依次被检查（仅检查索引和文件开头，因此速度很快；普通图片、音频和视频会被跳过）。\n• 列表按问题优先排序。筛选：全部、!、✕、✓。\n• 点击文件可查看完整结果，返回即可回到列表。\n• 导出 .txt 会保存整个文件夹的摘要。 | 게임 폴더를 선택합니다. 안에 있는 모든 아카이브와 스크립트를 차례로 검사합니다(인덱스와 파일 시작 부분만 확인하므로 빠르며, 일반 이미지, 오디오, 비디오는 건너뜁니다).\n• 목록은 문제가 있는 항목이 먼저 오도록 정렬됩니다. 필터: 전체, !, ✕, ✓.\n• 파일을 탭하면 전체 결과가 표시되고, 뒤로를 누르면 목록으로 돌아갑니다.\n• .txt 내보내기는 폴더 전체의 요약을 저장합니다.
Settings tab. Tool Settings are shown right at the top and save automatically when changed. App Settings opens from its menu; every change is applied and saved automatically.\n• Tool Settings: what to do when a file already exists on export (Overwrite, Skip, Rename) and the Default Output Folder used when no Output Folder is chosen.\n• Display settings: Display Style (Blue Blossom (default), Classic, Minimal, Soft), Navigation Bar Style (Classic Floating (default), Classic, Floating, Floating Icons, Floating Button), theme mode (Follow system, Light, Dark or Schedule with dark start/end hours; default Follow system), theme colour (hidden while the Blue Blossom style is selected, because that style has its own colours), and switches for Animations and Haptic feedback. System settings also has a "Open with… for all files" switch.\n• Language settings: Follow system (default), English, Japanese, Chinese, Korean or Indonesian. If the system language is not supported, English is used. Japanese, Chinese and Korean currently cover only part of the interface (main menu, settings and Game Assets); the rest is shown in English. Kanji/hanzi/hangul use the system font.\n• System settings: Engine label on Game Assets covers (off by default), Background Processing (keeps running when the app is closed or the screen is off, with a notification), Keep screen on while running, Confirm exit for the Translation Editor and Value Editor (asks first when there are unsaved changes), and Native text input (uses Android's built-in text fields to avoid bugs). | 設定タブ。ツール設定は一番上に表示され、変更すると自動的に保存されます。アプリ設定はそのメニューから開き、すべての変更は自動的に適用・保存されます。\n• ツール設定：エクスポート時にファイルがすでに存在する場合の動作（上書き、スキップ、名前を変更）と、出力フォルダーが選ばれていないときに使う既定の出力フォルダー。\n• 表示設定：表示スタイル（青い桜（初期設定）、クラシック、ミニマル、ソフト）、ナビゲーションバーのスタイル（クラシックフローティング（初期設定）、クラシック、フローティング、フローティングアイコン、フローティングボタン）、テーマモード（システムに従う、ライト、ダーク、またはダークの開始・終了時刻を指定するスケジュール。初期設定はシステムに従う）、テーマカラー（青い桜スタイルの選択中は専用の色を使うため非表示）、アニメーションと触覚フィードバックのスイッチ。システム設定には「すべてのファイルを開く」スイッチもあります。\n• 言語設定：システムに従う（初期設定）、英語、日本語、中国語、韓国語、インドネシア語。システム言語が未対応の場合は英語が使われます。日本語、中国語、韓国語は現在、画面の一部（メインメニュー、設定、ゲームアセット）のみ対応しており、それ以外は英語で表示されます。漢字／ハングルにはシステムフォントが使われます。\n• システム設定：ゲームアセットのカバーにエンジン名を表示（初期設定はオフ）、バックグラウンド処理（アプリを閉じたり画面がオフになっても実行を続け、通知を表示します）、実行中は画面をオンにしておく、翻訳エディターと値エディターの終了確認（未保存の変更があるときに先に確認します）、ネイティブテキスト入力（不具合を避けるため Android 標準のテキスト欄を使います）。 | 设置标签页。工具设置显示在最上方，更改后会自动保存。应用设置可从其菜单打开，所有更改都会自动应用并保存。\n• 工具设置：导出时文件已存在的处理方式（覆盖、跳过、重命名），以及未选择输出文件夹时使用的默认输出文件夹。\n• 显示设置：显示风格（蓝色樱花（默认）、经典、极简、柔和）、导航栏风格（经典悬浮（默认）、经典、悬浮、悬浮图标、悬浮按钮）、主题模式（跟随系统、浅色、深色，或设置深色开始/结束时间的定时模式；默认跟随系统）、主题颜色（选择蓝色樱花风格时隐藏，因为该风格有自己的配色），以及动画和触觉反馈开关。系统设置中还有“用此应用打开所有文件”开关。\n• 语言设置：跟随系统（默认）、英语、日语、中文、韩语或印尼语。如果系统语言不受支持，则使用英语。日语、中文和韩语目前仅覆盖部分界面（主菜单、设置和游戏资源），其余部分以英语显示。汉字/韩文使用系统字体。\n• 系统设置：在游戏资源封面上显示引擎标签（默认关闭）、后台处理（关闭应用或熄屏后仍继续运行，并显示通知）、运行时保持屏幕常亮、翻译编辑器和值编辑器的退出确认（有未保存的更改时会先询问），以及原生文本输入（使用 Android 内置文本框以避免问题）。 | 설정 탭. 도구 설정은 맨 위에 표시되며 변경하면 자동으로 저장됩니다. 앱 설정은 해당 메뉴에서 열 수 있으며, 모든 변경 사항은 자동으로 적용되고 저장됩니다.\n• 도구 설정: 내보낼 때 파일이 이미 있을 경우의 동작(덮어쓰기, 건너뛰기, 이름 바꾸기)과, 출력 폴더를 선택하지 않았을 때 사용하는 기본 출력 폴더.\n• 화면 설정: 화면 스타일(푸른 벚꽃(기본값), 클래식, 미니멀, 소프트), 내비게이션 바 스타일(클래식 플로팅(기본값), 클래식, 플로팅, 플로팅 아이콘, 플로팅 버튼), 테마 모드(시스템 설정 따르기, 라이트, 다크 또는 다크 시작/종료 시간을 정하는 일정; 기본값은 시스템 설정 따르기), 테마 색상(푸른 벚꽃 스타일을 선택하면 자체 색상을 쓰므로 숨김), 애니메이션과 햅틱 피드백 스위치. 시스템 설정에는 “모든 파일 열기” 스위치도 있습니다.\n• 언어 설정: 시스템 설정 따르기(기본값), 영어, 일본어, 중국어, 한국어 또는 인도네시아어. 시스템 언어가 지원되지 않으면 영어가 사용됩니다. 일본어, 중국어, 한국어는 현재 인터페이스의 일부(메인 메뉴, 설정, 게임 에셋)만 지원하며, 나머지는 영어로 표시됩니다. 한자/한글에는 시스템 글꼴이 사용됩니다.\n• 시스템 설정: 게임 에셋 표지에 엔진 라벨 표시(기본값은 꺼짐), 백그라운드 처리(앱을 닫거나 화면이 꺼져도 계속 실행되며 알림이 표시됩니다), 실행 중 화면 켜 두기, 번역 편집기와 값 편집기의 종료 확인(저장하지 않은 변경 사항이 있으면 먼저 물어봅니다), 기본 텍스트 입력(오류를 피하기 위해 Android 기본 텍스트 필드를 사용합니다).
Some games are recognised by their developer's archive format. When the engine name is known the list uses it with the developer in brackets, e.g. Adv32 (Circus) or FVP (Favorite). When it is not known (Escu:de, HexenHaus), the developer name is used. One developer can use different engines per title; if a game does not match, try another engine (e.g. Kirikiri or NeXAS for newer Circus titles). | 一部のゲームは、開発元のアーカイブ形式で認識されます。エンジン名が分かっている場合、リストにはエンジン名と、括弧内に開発元が表示されます（例：Adv32 (Circus)、FVP (Favorite)）。エンジン名が分からない場合（Escu:de、HexenHaus）は、開発元の名前が使われます。同じ開発元でもタイトルごとに異なるエンジンを使うことがあります。ゲームが一致しない場合は、別のエンジンを試してください（例：Circus の新しいタイトルには Kirikiri や NeXAS）。 | 部分游戏可通过其开发商的压缩包格式识别。当引擎名称已知时，列表会使用该名称，并在括号中标注开发商，例如 Adv32 (Circus) 或 FVP (Favorite)。当引擎未知时（Escu:de、HexenHaus），则使用开发商名称。同一开发商的不同作品可能使用不同的引擎；如果游戏不匹配，请尝试其他引擎（例如 Circus 的较新作品可尝试 Kirikiri 或 NeXAS）。 | 일부 게임은 개발사의 아카이브 형식으로 인식됩니다. 엔진 이름을 알 수 있으면 목록에 엔진 이름과 괄호 안의 개발사가 표시됩니다(예: Adv32 (Circus), FVP (Favorite)). 엔진을 알 수 없으면(Escu:de, HexenHaus) 개발사 이름이 사용됩니다. 한 개발사가 작품마다 다른 엔진을 사용할 수도 있으므로, 게임이 맞지 않으면 다른 엔진을 시도해 보세요(예: Circus의 최신 작품에는 Kirikiri나 NeXAS).
"""

    val ALL = listOf(T0, T1, T2, T3, T4, T5, T6)
}
