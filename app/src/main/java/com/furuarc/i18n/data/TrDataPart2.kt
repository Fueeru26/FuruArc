package com.furuarc.i18n.data

/** Translation data for JA/ZH/KO, part 2 (English | Japanese | Chinese | Korean). Split so each constant stays under 64 KB. */
internal object TrDataPart2 {
    const val T7 = """
For Scene.pck you need not: the key is found automatically from the scene data. For Gameexe.dat, open Key Finder on the game folder (with Scene.pck), copy the key and paste it into the Key option. The Siglus key is not stored whole in SiglusEngine.exe (it is assembled at run time), so it is derived from the scene data. | Scene.pck の場合、キーは不要です。キーはシーンデータから自動的に見つかります。Gameexe.dat の場合は、ゲームフォルダー（Scene.pck を含む）でキーファインダーを開き、キーをコピーして、キーオプションに貼り付けてください。Siglus のキーは SiglusEngine.exe にそのままの形では保存されておらず（実行時に組み立てられます）、シーンデータから導き出されます。 | 对于 Scene.pck，不需要密钥：密钥会从场景数据中自动找到。对于 Gameexe.dat，请在游戏文件夹（包含 Scene.pck）上打开密钥查找器，复制密钥并粘贴到密钥选项中。Siglus 的密钥并未完整存储在 SiglusEngine.exe 中（它在运行时才组装），因此是从场景数据中推导出来的。 | Scene.pck에는 키가 필요하지 않습니다. 키는 장면 데이터에서 자동으로 찾습니다. Gameexe.dat의 경우 게임 폴더(Scene.pck 포함)에서 키 파인더를 열고, 키를 복사하여 키 옵션에 붙여넣으세요. Siglus 키는 SiglusEngine.exe에 통째로 저장되어 있지 않고(실행 중에 조합됩니다) 장면 데이터에서 도출됩니다.
Export Text → translate in the Translation Editor (or any editor) → Import Text into the data folder. Replace the game's data with the result. | テキストをエクスポート → 翻訳エディター（または任意のエディター）で翻訳 → データフォルダーにテキストをインポート。その結果でゲームのデータを置き換えてください。 | 导出文本 → 在翻译编辑器（或任意编辑器）中翻译 → 将文本导入到数据文件夹中。然后用结果替换游戏的数据。 | 텍스트 내보내기 → 번역 편집기(또는 아무 편집기)에서 번역 → 데이터 폴더에 텍스트 가져오기. 그 결과로 게임의 데이터를 교체하세요.
One file → File Inspection. A whole game folder → Folder Inspection. Two versions of a file (e.g. before and after an update) → Compare Files. A translation export → Translation Scan. To check that packing and unpacking work for every format on this device → Format Test. | 1つのファイル → ファイル検査。ゲームフォルダー全体 → フォルダー検査。ファイルの2つのバージョン（例：アップデート前後）→ ファイル比較。翻訳エクスポート → 翻訳スキャン。この端末で、すべての形式のパックと展開が動作するか確認する → フォーマットテスト。 | 单个文件 → 文件检查。整个游戏文件夹 → 文件夹检查。同一文件的两个版本（例如更新前后）→ 比较文件。翻译导出文件 → 翻译扫描。检查此设备上每种格式的打包和解包是否正常 → 格式测试。 | 파일 하나 → 파일 검사. 게임 폴더 전체 → 폴더 검사. 한 파일의 두 버전(예: 업데이트 전후) → 파일 비교. 번역 내보내기 파일 → 번역 스캔. 이 기기에서 모든 형식의 묶기와 풀기가 동작하는지 확인 → 포맷 테스트.
Inspection runs in batches of 5000 files. When it finishes, tap Continue with the next batch to check the rest. The summary (size, file count, engine) always covers the whole folder. | 検査は5000ファイルごとのバッチで実行されます。完了したら、「次のバッチを続ける」をタップして残りをチェックしてください。概要（サイズ、ファイル数、エンジン）は常にフォルダー全体が対象です。 | 检查以每批 5000 个文件的方式运行。完成后，点击“继续下一批”检查其余文件。摘要（大小、文件数、引擎）始终涵盖整个文件夹。 | 검사는 5000개 파일 단위의 배치로 실행됩니다. 끝나면 "다음 배치 계속"을 탭하여 나머지를 검사하세요. 요약(크기, 파일 수, 엔진)은 항상 폴더 전체를 기준으로 합니다.
Why does Compare say "same" although the archive content differs? | アーカイブの内容が違うのに、比較で「同じ」と表示されるのはなぜですか？ | 为什么压缩包内容不同，比较却显示“相同”？ | 아카이브 내용이 다른데 비교에서 "동일"이라고 나오는 이유는 무엇인가요?
Are my original files modified? | 元のファイルは変更されますか？ | 我的原始文件会被修改吗？ | 원본 파일이 수정되나요?
Siglus Scene.pck fails to unpack, or Pack Archive asks for the .meta file | Siglus Scene.pck を展開できない、または アーカイブをパックで .meta ファイルを求められる | Siglus Scene.pck 解包失败，或打包压缩包时要求提供 .meta 文件 | Siglus Scene.pck가 풀리지 않거나, 아카이브 묶기에서 .meta 파일을 요구합니다
How do I report a problem or suggest something? | 問題の報告や提案はどうすればよいですか？ | 如何报告问题或提出建议？ | 문제를 신고하거나 제안하려면 어떻게 하나요?
RPGM game shows a black screen or crashes after changing plugins | プラグインを変更した後、RPGM ゲームが黒い画面になる、またはクラッシュする | 更改插件后，RPGM 游戏出现黑屏或崩溃 | 플러그인을 바꾼 뒤 RPGM 게임에서 검은 화면이 나오거나 충돌합니다
Extracted content is corrupt or will not open | 展開した内容が壊れている、または開けない | 提取出的内容已损坏或无法打开 | 추출한 내용이 손상되었거나 열리지 않습니다
Translations look cut off or colour codes break in the game | 翻訳が途切れる、またはゲーム内で色コードが崩れる | 翻译显示被截断，或颜色代码在游戏中出错 | 번역이 잘려 보이거나 게임에서 색상 코드가 깨집니다
Storage is full | ストレージがいっぱいです | 存储空间已满 | 저장 공간이 가득 찼습니다
The app closes by itself or shows a blank screen | アプリが勝手に終了する、または空白の画面が表示される | 应用自行关闭或显示空白屏幕 | 앱이 저절로 종료되거나 빈 화면이 표시됩니다
Extract a visual novel archive.\n• Pick the archive. The format is detected automatically and its info (format, file count, supported engines) is shown.\n• If the format has options (e.g. filename encoding or XOR key) they appear below. Changing the encoding reloads the file list.\n• "View archive contents" browses files and folders with search and image/text Preview.\n• "Select files" extracts only part of the archive.\n• Pick an output folder and start. Afterwards you get Open Folder, Copy Log and Verify.\n• Preview supports images, audio (ogg, mp3, wav, m4a, flac, etc. with play/pause and a seek bar) and text. Long text is split into 50 KB pages with ‹ › buttons and a Copy this page button. | ビジュアルノベルのアーカイブを展開します。\n• アーカイブを選択します。形式は自動的に検出され、形式・ファイル数・対応エンジンなどの情報が表示されます。\n• 形式にオプション(ファイル名のエンコードやXORキーなど)がある場合は、下に表示されます。エンコードを変更するとファイル一覧が再読み込みされます。\n• 「アーカイブの内容を表示」では、検索と画像/テキストのプレビュー付きでファイルやフォルダを閲覧できます。\n• 「ファイルを選択」を使うと、アーカイブの一部だけを展開できます。\n• 出力フォルダを選んで開始します。完了後は「フォルダを開く」「ログをコピー」「検証」が使えます。\n• プレビューは画像、音声(ogg、mp3、wav、m4a、flacなど。再生/一時停止とシークバー付き)、テキストに対応しています。長いテキストは50 KBごとのページに分割され、‹ › ボタンと「このページをコピー」ボタンが使えます。 | 解包视觉小说压缩包。\n• 选择压缩包。应用会自动识别格式，并显示其信息（格式、文件数量、支持的引擎）。\n• 如果该格式有选项（例如文件名编码或 XOR 密钥），会显示在下方。更改编码会重新加载文件列表。\n• “查看压缩包内容”可浏览文件和文件夹，支持搜索以及图片/文本预览。\n• “选择文件”只解包压缩包中的一部分。\n• 选择输出文件夹后开始。完成后可使用“打开文件夹”、“复制日志”和“验证”。\n• 预览支持图片、音频（ogg、mp3、wav、m4a、flac 等，带播放/暂停和进度条）以及文本。长文本会按每页 50 KB 分页，可使用 ‹ › 按钮和“复制本页”按钮。 | 비주얼 노벨 아카이브를 풉니다.\n• 아카이브를 선택합니다. 형식이 자동으로 감지되며 형식, 파일 수, 지원 엔진 등의 정보가 표시됩니다.\n• 해당 형식에 옵션(예: 파일 이름 인코딩 또는 XOR 키)이 있으면 아래에 나타납니다. 인코딩을 변경하면 파일 목록이 다시 로드됩니다.\n• "아카이브 내용 보기"에서는 검색과 이미지/텍스트 미리보기와 함께 파일과 폴더를 탐색할 수 있습니다.\n• "파일 선택"은 아카이브의 일부만 풉니다.\n• 출력 폴더를 선택하고 시작합니다. 완료 후 "폴더 열기", "로그 복사", "검증"을 사용할 수 있습니다.\n• 미리보기는 이미지, 오디오(ogg, mp3, wav, m4a, flac 등, 재생/일시정지 및 탐색 막대 지원), 텍스트를 지원합니다. 긴 텍스트는 50 KB 단위 페이지로 나뉘며 ‹ › 버튼과 "이 페이지 복사" 버튼을 사용할 수 있습니다.
Converts game asset formats. The menu is in Support Tools, between File Helper Tools and Key Finder.\n• Every converter has a File / Folder toggle at the top. Files can be multi-selected; Folder processes all matching files (choose Include subfolders to recurse; the structure is kept in the output folder). Output Format defaults to Follow Source (same format as each source file); if the source format is not available as an output (e.g. MP3), red text appears and you must pick a format manually.\n• Compress (audio, image, video): choose Quality (1%–100% slider, 100% = no compression; the quality is compressed) or Size (estimated result size in KB; the size is targeted and must not exceed the source file size). PNG is compressed by reducing the number of colors. If the output format is the same the file is compressed directly; otherwise it is converted first, then compressed. Folder mode has an Only compress if larger than X KB option. The estimated result size is shown above the Start Conversion button; progress (percent and time left) and the result (Source vs Result size comparison) are shown below it. Folder mode exports into the output folder under the source folder's name (source "aset" + output "hasil" gives "hasil/aset/...").\n• Settings sections can be expanded/collapsed by tapping their title (like the Q&A menu). Settings Presets saves and applies all converter settings (built-in presets and Last used settings are included).\n• Folder mode: choose which source extensions to process (Source Extensions section); Create a sample and compare with the source (audio and image) converts one file first and shows a before/after comparison (audio is playable); Replace original files backs the original up to a _backup folder before overwriting it.\n• When finished, Result Files lists every file with an Undo button (deletes the result, or restores the original from _backup), a per-extension summary, and a completion notification.\n• Audio: Volume normalization (evens out loudness), Trim silence at start/end, and Keep OGG loop tags (LOOPSTART/LOOPLENGTH; written to both OGG Vorbis and OGG Opus). Image: PNG is compressed into a palette PNG (dithering option), and Round to a multiple keeps tileset sizes grid-aligned.\n• Audio: M4A (AAC), OGG (Opus, Android 10+), WAV, MP3, FLAC or OGG (Vorbis); set bitrate, sample rate, mono/stereo and volume (1%–200% slider). Video files can also be a source (the audio is extracted). MP3, FLAC and OGG (Vorbis) are encoded by Java code inside the app (not Android's encoders), so they are slower than M4A/Opus on long files. Notes: MP3 supports only 8000–48000 Hz and standard bitrates (values are rounded to the nearest); FLAC is lossless (bitrate is unused) and slightly larger than flac -3; OGG (Vorbis) always uses 44100 or 48000 Hz and stereo (mono sources are duplicated to two channels). Choose OGG (Vorbis) for looping BGM in RPGM MV/MZ and Ren'Py because the loop tags are written.\n• Image: PNG, JPG or WebP; set Resolution (Original, Percent with a 1%–100% slider, or Size Width × Height in px with Keep source aspect ratio), rotation and the JPG background for transparent images.\n• Video: MP4 (H.264 or H.265) or WebM (VP9); set resolution, bitrate (dropdown, default Auto), frame rate and audio. It can take a long time; keep the app open.\n• Mixed Assets: Folder mode only, for a folder holding audio, images and video together. Files are grouped by extension; each type has its own rules section (output format, compression, Advanced Settings) opened by tapping its title, and the switch on the right decides whether that type is processed (types missing from the folder are disabled automatically). Audio and images are processed first, video last. The Copy unrecognized files as they are option copies other files into the output folder. Text and Special are not included.\n• When finished, if some results are larger than their sources a Discard larger results button appears (with confirmation); the Cancel button during a run also asks for confirmation.\n• Special Assets: Circus .pcm (XPCM) audio to OGG/WAV and Circus .crx images to PNG (differential CRX is merged with its base image). Each converter also has per-engine presets (RPGM, Ren'Py, Kirikiri).\n• Text Encoding: Shift-JIS/GBK/Big5/EUC-KR/EUC-JP to UTF-8 or back, with BOM, line ending and invalid-character options. Folder mode only processes the extensions you enter.\n• Input Format and Output Format options are sorted A–Z ("All Available Formats" and "Follow Source" stay on top). Long explanations across the app are packed into a "See details (?)" link; tap it to open, tap anywhere to close.\n• After a conversion, Check Compatibility compares the results with the target engine's rules (format, file names, image size, text encoding). In Overwrite Originals mode a Repack this folder button jumps straight to Pack.\n• If the result file exists: Rename, Overwrite or Skip. Results are written to the output folder; source files are never changed. | ゲームアセットの形式を変換します。メニューは「サポートツール」内の「ファイルヘルパーツール」と「キーファインダー」の間にあります。\n• すべてのコンバーターの上部に「ファイル / フォルダ」の切り替えがあります。ファイルは複数選択できます。フォルダでは条件に合うすべてのファイルを処理します(「サブフォルダを含める」を選ぶと再帰的に処理し、構成は出力フォルダにそのまま保たれます)。出力形式の初期値は「元の形式に合わせる」(各元ファイルと同じ形式)です。元の形式が出力形式として使えない場合(MP3など)は赤字が表示されるので、手動で形式を選んでください。\n• 圧縮(音声、画像、動画): 「品質」(1%~100%のスライダー。100% = 無圧縮。品質を指定して圧縮します)または「サイズ」(結果の推定サイズをKB単位で指定。サイズを目標に圧縮し、元ファイルのサイズを超えてはいけません)を選びます。PNGは色数を減らして圧縮します。出力形式が同じ場合は直接圧縮し、異なる場合は先に変換してから圧縮します。フォルダモードには「Xキロバイトより大きい場合のみ圧縮」オプションがあります。推定結果サイズは「変換開始」ボタンの上に、進捗(パーセントと残り時間)と結果(元と結果のサイズ比較)はその下に表示されます。フォルダモードでは、元フォルダ名のフォルダの下に出力フォルダへ書き出されます(元が「aset」、出力が「hasil」なら「hasil/aset/...」になります)。\n• 設定セクションは、タイトルをタップすると展開/折りたたみできます(Q&Aメニューと同様です)。「設定プリセット」では、コンバーターのすべての設定を保存・適用できます(組み込みプリセットと「前回使用した設定」を含みます)。\n• フォルダモード: 処理する元の拡張子を選べます(「元の拡張子」セクション)。「サンプルを作成して元と比較」(音声と画像)は、まず1ファイルだけ変換して変換前後の比較を表示します(音声は再生できます)。「元ファイルを置き換える」は、上書きする前に元ファイルを_backupフォルダにバックアップします。\n• 完了すると、「結果ファイル」にすべてのファイルが「元に戻す」ボタン付きで一覧表示されます(結果を削除するか、_backupから元ファイルを復元します)。拡張子ごとの集計と完了通知も表示されます。\n• 音声: 「音量の正規化」(音量を均一にします)、「先頭/末尾の無音をカット」、「OGGループタグを保持」(LOOPSTART/LOOPLENGTH。OGG VorbisとOGG Opusの両方に書き込まれます)。画像: PNGはパレットPNG(ディザリングのオプションあり)に圧縮され、「倍数に丸める」でタイルセットのサイズがグリッドに揃います。\n• 音声: M4A (AAC)、OGG (Opus、Android 10以上)、WAV、MP3、FLAC、OGG (Vorbis)に対応し、ビットレート、サンプルレート、モノラル/ステレオ、音量(1%~200%のスライダー)を設定できます。動画ファイルも元ファイルにできます(音声を抽出します)。MP3、FLAC、OGG (Vorbis)はアプリ内のJavaコードでエンコードされるため(Androidのエンコーダーは使いません)、長いファイルではM4A/Opusより遅くなります。注意: MP3は8000~48000 Hzと標準ビットレートのみ対応です(値は最も近いものに丸められます)。FLACは可逆圧縮です(ビットレートは使いません)。flac -3よりわずかに大きくなります。OGG (Vorbis)は常に44100 Hzまたは48000 Hzのステレオになります(モノラルの元ファイルは2チャンネルに複製されます)。RPGM MV/MZやRen'PyでループBGMを使う場合は、ループタグが書き込まれるOGG (Vorbis)を選んでください。\n• 画像: PNG、JPG、WebPに対応し、「解像度」(「元のまま」、1%~100%のスライダーの「パーセント」、または「サイズ」で幅×高さをpx指定し「元のアスペクト比を保持」)、回転、透過画像用のJPG背景色を設定できます。\n• 動画: MP4 (H.264またはH.265)、WebM (VP9)に対応し、解像度、ビットレート(ドロップダウン。初期値は「自動」)、フレームレート、音声を設定できます。長時間かかることがあるので、アプリを開いたままにしてください。\n• 混合アセット: フォルダモード専用で、音声・画像・動画が一緒に入ったフォルダ向けです。ファイルは拡張子ごとにグループ化され、種類ごとに独自のルールセクション(出力形式、圧縮、詳細設定)があり、タイトルをタップして開きます。右側のスイッチでその種類を処理するかどうかを決めます(フォルダにない種類は自動的に無効になります)。音声と画像が先に処理され、動画は最後です。「認識できないファイルをそのままコピー」オプションを使うと、その他のファイルを出力フォルダにコピーします。テキストと特殊は含まれません。\n• 完了時に、元より大きくなった結果がある場合は「大きくなった結果を破棄」ボタンが表示されます(確認あり)。実行中の「キャンセル」ボタンも確認が表示されます。\n• 特殊アセット: Circusの.pcm (XPCM)音声をOGG/WAVに、Circusの.crx画像をPNGに変換します(差分CRXはベース画像と合成されます)。各コンバーターにはエンジン別のプリセット(RPGM、Ren'Py、Kirikiri)もあります。\n• テキストエンコード: Shift-JIS/GBK/Big5/EUC-KR/EUC-JPからUTF-8へ、またはその逆に変換します。BOM、改行コード、無効な文字のオプションがあります。フォルダモードでは入力した拡張子のみ処理します。\n• 入力形式と出力形式のオプションはA~Z順に並びます(「すべての対応形式」と「元の形式に合わせる」は先頭に固定)。アプリ内の長い説明は「詳細を見る (?)」リンクにまとめられており、タップで開き、どこかをタップすると閉じます。\n• 変換後、「互換性チェック」で結果を対象エンジンのルール(形式、ファイル名、画像サイズ、テキストエンコード)と照合できます。「元ファイルを上書き」モードでは、「このフォルダを再パック」ボタンからすぐに「パック」へ移動できます。\n• 結果ファイルが既に存在する場合は、「名前を変更」「上書き」「スキップ」から選びます。結果は出力フォルダに書き込まれ、元ファイルが変更されることはありません。 | 转换游戏资源格式。该菜单位于“辅助工具”中，在“文件辅助工具”和“密钥查找器”之间。\n• 每个转换器顶部都有“文件 / 文件夹”切换。文件可以多选；文件夹模式会处理所有匹配的文件（选择“包含子文件夹”可递归处理，目录结构会保留在输出文件夹中）。输出格式默认为“跟随源格式”（与每个源文件的格式相同）；如果源格式无法作为输出格式（例如 MP3），会显示红色文字，此时必须手动选择格式。\n• 压缩（音频、图片、视频）：选择“质量”（1%–100% 滑块，100% = 不压缩；按质量进行压缩）或“大小”（以 KB 为单位的预估结果大小；以该大小为目标，且不能超过源文件大小）。PNG 通过减少颜色数量来压缩。如果输出格式相同，则直接压缩；否则先转换再压缩。文件夹模式有“仅当大于 X KB 时才压缩”选项。预估结果大小显示在“开始转换”按钮上方；进度（百分比和剩余时间）和结果（源文件与结果大小对比）显示在按钮下方。文件夹模式会以源文件夹的名称导出到输出文件夹下（源文件夹“aset”+ 输出文件夹“hasil”会得到“hasil/aset/...”）。\n• 点击标题可展开/折叠设置部分（与问答菜单相同）。“设置预设”可保存并应用转换器的所有设置（包括内置预设和“上次使用的设置”）。\n• 文件夹模式：可选择要处理的源扩展名（“源扩展名”部分）；“创建样本并与源文件对比”（音频和图片）会先转换一个文件，并显示转换前后的对比（音频可播放）；“替换原文件”会在覆盖之前先把原文件备份到 _backup 文件夹。\n• 完成后，“结果文件”会列出每个文件，并带有“撤销”按钮（删除结果，或从 _backup 恢复原文件），还有按扩展名的汇总和完成通知。\n• 音频：“音量标准化”（使响度均衡）、“裁剪开头/结尾的静音”以及“保留 OGG 循环标签”（LOOPSTART/LOOPLENGTH；会同时写入 OGG Vorbis 和 OGG Opus）。图片：PNG 会被压缩为调色板 PNG（可选抖动），“取整为倍数”可使图块集尺寸与网格对齐。\n• 音频：M4A (AAC)、OGG (Opus，Android 10 及以上)、WAV、MP3、FLAC 或 OGG (Vorbis)；可设置比特率、采样率、单声道/立体声和音量（1%–200% 滑块）。视频文件也可以作为源文件（提取其中的音频）。MP3、FLAC 和 OGG (Vorbis) 由应用内的 Java 代码编码（不使用 Android 的编码器），因此处理长文件时比 M4A/Opus 慢。注意：MP3 仅支持 8000–48000 Hz 和标准比特率（数值会取最接近的值）；FLAC 是无损的（不使用比特率），体积比 flac -3 略大；OGG (Vorbis) 始终使用 44100 或 48000 Hz 和立体声（单声道源会复制为双声道）。在 RPGM MV/MZ 和 Ren'Py 中使用循环 BGM 时，请选择 OGG (Vorbis)，因为它会写入循环标签。\n• 图片：PNG、JPG 或 WebP；可设置“分辨率”（“原始大小”、带 1%–100% 滑块的“百分比”，或以 px 为单位的“尺寸”宽 × 高并“保持源宽高比”）、旋转，以及透明图片的 JPG 背景色。\n• 视频：MP4 (H.264 或 H.265) 或 WebM (VP9)；可设置分辨率、比特率（下拉菜单，默认“自动”）、帧率和音频。可能需要很长时间，请保持应用打开。\n• 混合资源：仅限文件夹模式，适用于同时包含音频、图片和视频的文件夹。文件按扩展名分组；每种类型都有自己的规则部分（输出格式、压缩、高级设置），点击其标题即可展开，右侧的开关决定是否处理该类型（文件夹中没有的类型会自动禁用）。先处理音频和图片，最后处理视频。“原样复制无法识别的文件”选项会把其他文件复制到输出文件夹。不包含文本和特殊类型。\n• 完成后，如果某些结果比源文件更大，会出现“丢弃更大的结果”按钮（需确认）；运行期间点击“取消”按钮同样需要确认。\n• 特殊资源：将 Circus 的 .pcm (XPCM) 音频转换为 OGG/WAV，将 Circus 的 .crx 图片转换为 PNG（差分 CRX 会与其基础图片合并）。每个转换器还提供各引擎的预设（RPGM、Ren'Py、Kirikiri）。\n• 文本编码：在 Shift-JIS/GBK/Big5/EUC-KR/EUC-JP 与 UTF-8 之间互相转换，可设置 BOM、换行符和无效字符选项。文件夹模式只处理您输入的扩展名。\n• 输入格式和输出格式选项按 A–Z 排序（“所有可用格式”和“跟随源格式”始终置顶）。应用中的长说明都收在“查看详情 (?)”链接里；点击打开，点击任意位置关闭。\n• 转换后，“检查兼容性”会将结果与目标引擎的规则（格式、文件名、图片尺寸、文本编码）进行对比。在“覆盖原文件”模式下，“重新打包此文件夹”按钮可直接跳转到“打包”。\n• 如果结果文件已存在：重命名、覆盖或跳过。结果会写入输出文件夹；源文件不会被更改。 | 게임 에셋 형식을 변환합니다. 메뉴는 지원 도구에서 파일 도우미 도구와 키 파인더 사이에 있습니다.\n• 모든 변환기 상단에 "파일 / 폴더" 전환이 있습니다. 파일은 여러 개를 선택할 수 있으며, 폴더는 일치하는 모든 파일을 처리합니다("하위 폴더 포함"을 선택하면 하위까지 처리하며 구조는 출력 폴더에 그대로 유지됩니다). 출력 형식의 기본값은 "원본 형식 따르기"(각 원본 파일과 같은 형식)입니다. 원본 형식을 출력 형식으로 쓸 수 없는 경우(예: MP3) 빨간 글씨가 나타나며 형식을 직접 선택해야 합니다.\n• 압축(오디오, 이미지, 비디오): "품질"(1%~100% 슬라이더, 100% = 압축 없음, 품질을 기준으로 압축) 또는 "크기"(KB 단위의 예상 결과 크기, 크기를 목표로 압축하며 원본 파일 크기를 넘을 수 없음)를 선택합니다. PNG는 색상 수를 줄여 압축합니다. 출력 형식이 같으면 바로 압축하고, 다르면 먼저 변환한 뒤 압축합니다. 폴더 모드에는 "X KB보다 클 때만 압축" 옵션이 있습니다. 예상 결과 크기는 "변환 시작" 버튼 위에, 진행률(퍼센트와 남은 시간)과 결과(원본과 결과 크기 비교)는 버튼 아래에 표시됩니다. 폴더 모드는 원본 폴더 이름으로 출력 폴더 아래에 내보냅니다(원본 "aset" + 출력 "hasil"이면 "hasil/aset/..."이 됩니다).\n• 설정 섹션은 제목을 탭하여 펼치거나 접을 수 있습니다(Q&A 메뉴와 같습니다). "설정 프리셋"은 변환기의 모든 설정을 저장하고 적용합니다(기본 제공 프리셋과 "마지막으로 사용한 설정" 포함).\n• 폴더 모드: 처리할 원본 확장자를 선택할 수 있습니다("원본 확장자" 섹션). "샘플을 만들어 원본과 비교"(오디오와 이미지)는 먼저 파일 하나를 변환하여 변환 전후 비교를 보여줍니다(오디오는 재생할 수 있습니다). "원본 파일 교체"는 덮어쓰기 전에 원본을 _backup 폴더에 백업합니다.\n• 완료되면 "결과 파일"에 모든 파일이 "되돌리기" 버튼과 함께 나열됩니다(결과를 삭제하거나 _backup에서 원본을 복원). 확장자별 요약과 완료 알림도 제공됩니다.\n• 오디오: "볼륨 정규화"(음량을 고르게 맞춤), "시작/끝 무음 자르기", "OGG 루프 태그 유지"(LOOPSTART/LOOPLENGTH, OGG Vorbis와 OGG Opus 모두에 기록됨). 이미지: PNG는 팔레트 PNG로 압축되며(디더링 옵션 있음), "배수로 반올림"은 타일셋 크기를 그리드에 맞춥니다.\n• 오디오: M4A (AAC), OGG (Opus, Android 10 이상), WAV, MP3, FLAC 또는 OGG (Vorbis)를 지원하며 비트레이트, 샘플 레이트, 모노/스테레오, 볼륨(1%~200% 슬라이더)을 설정할 수 있습니다. 비디오 파일도 원본으로 사용할 수 있습니다(오디오를 추출). MP3, FLAC, OGG (Vorbis)는 앱 내부의 Java 코드로 인코딩되므로(Android 인코더를 사용하지 않음) 긴 파일에서는 M4A/Opus보다 느립니다. 참고: MP3는 8000~48000 Hz와 표준 비트레이트만 지원합니다(값은 가장 가까운 값으로 반올림됩니다). FLAC은 무손실이며(비트레이트는 사용되지 않음) flac -3보다 약간 큽니다. OGG (Vorbis)는 항상 44100 또는 48000 Hz와 스테레오를 사용합니다(모노 원본은 두 채널로 복제됨). RPGM MV/MZ와 Ren'Py에서 반복 BGM을 쓸 때는 루프 태그가 기록되는 OGG (Vorbis)를 선택하세요.\n• 이미지: PNG, JPG 또는 WebP를 지원하며 "해상도"("원본", 1%~100% 슬라이더의 "퍼센트", 또는 px 단위의 "크기" 가로 × 세로와 "원본 가로세로 비율 유지"), 회전, 투명 이미지용 JPG 배경을 설정할 수 있습니다.\n• 비디오: MP4 (H.264 또는 H.265) 또는 WebM (VP9)을 지원하며 해상도, 비트레이트(드롭다운, 기본값 "자동"), 프레임 레이트, 오디오를 설정할 수 있습니다. 시간이 오래 걸릴 수 있으니 앱을 열어 두세요.\n• 혼합 에셋: 폴더 모드 전용이며 오디오, 이미지, 비디오가 함께 들어 있는 폴더용입니다. 파일은 확장자별로 그룹화되며 각 유형에는 자체 규칙 섹션(출력 형식, 압축, 고급 설정)이 있어 제목을 탭하여 엽니다. 오른쪽 스위치로 해당 유형을 처리할지 결정합니다(폴더에 없는 유형은 자동으로 비활성화됨). 오디오와 이미지를 먼저 처리하고 비디오는 마지막에 처리합니다. "인식되지 않는 파일을 그대로 복사" 옵션은 다른 파일을 출력 폴더로 복사합니다. 텍스트와 특수 에셋은 포함되지 않습니다.\n• 완료되었을 때 일부 결과가 원본보다 크면 "더 큰 결과 버리기" 버튼이 나타납니다(확인 절차 있음). 실행 중 "취소" 버튼도 확인을 요청합니다.\n• 특수 에셋: Circus .pcm (XPCM) 오디오를 OGG/WAV로, Circus .crx 이미지를 PNG로 변환합니다(차분 CRX는 기본 이미지와 합쳐집니다). 각 변환기에는 엔진별 프리셋(RPGM, Ren'Py, Kirikiri)도 있습니다.\n• 텍스트 인코딩: Shift-JIS/GBK/Big5/EUC-KR/EUC-JP를 UTF-8로 또는 그 반대로 변환하며 BOM, 줄 바꿈, 잘못된 문자 옵션이 있습니다. 폴더 모드는 입력한 확장자만 처리합니다.\n• 입력 형식과 출력 형식 옵션은 A~Z 순으로 정렬됩니다("사용 가능한 모든 형식"과 "원본 형식 따르기"는 맨 위에 유지). 앱 전반의 긴 설명은 "자세히 보기 (?)" 링크에 담겨 있으며, 탭하면 열리고 아무 곳이나 탭하면 닫힙니다.\n• 변환 후 "호환성 확인"은 결과를 대상 엔진의 규칙(형식, 파일 이름, 이미지 크기, 텍스트 인코딩)과 비교합니다. "원본 덮어쓰기" 모드에서는 "이 폴더 다시 묶기" 버튼으로 바로 묶기로 이동할 수 있습니다.\n• 결과 파일이 이미 있는 경우: 이름 바꾸기, 덮어쓰기 또는 건너뛰기. 결과는 출력 폴더에 기록되며 원본 파일은 절대 변경되지 않습니다.
Support Tools > File Toolkit > File Cutter | サポートツール > ファイルツールキット > ファイルカッター | 辅助工具 > 文件工具箱 > 文件切割器 | 지원 도구 > 파일 툴킷 > 파일 커터
Support Tools > File Toolkit > Batch Rename | サポートツール > ファイルツールキット > 一括名前変更 | 辅助工具 > 文件工具箱 > 批量重命名 | 지원 도구 > 파일 툴킷 > 일괄 이름 바꾸기
VN Tools > Engine List | VNツール > エンジン一覧 | VN 工具 > 引擎列表 | VN 도구 > 엔진 목록
RPGM Tools > Cheat / Save | RPGMツール > チート / セーブ | RPGM 工具 > 修改器 / 存档 | RPGM 도구 > 치트 / 세이브
File & Folder Inspector (main menu) | ファイル・フォルダー検査(メインメニュー) | 文件与文件夹检查器（主菜单） | 파일 및 폴더 검사기(메인 메뉴)
File & Folder Inspector > Compare Files | ファイル・フォルダー検査 > ファイル比較 | 文件与文件夹检查器 > 文件比较 | 파일 및 폴더 검사기 > 파일 비교
Tips | ヒント | 小贴士 | 팁
How does the app recognise an archive format? | アプリはどのようにアーカイブの形式を判別しますか? | 应用如何识别压缩包格式？ | 앱은 아카이브 형식을 어떻게 인식하나요?
What is the XOR key in archive options? | アーカイブオプションのXORキーとは何ですか? | 压缩包选项中的 XOR 密钥是什么？ | 아카이브 옵션의 XOR 키란 무엇인가요?
How do I translate a visual novel? | ビジュアルノベルを翻訳するにはどうすればいいですか? | 如何翻译视觉小说？ | 비주얼 노벨은 어떻게 번역하나요?
How do I make sure my downloaded archive is not corrupt? | ダウンロードしたアーカイブが壊れていないことを確認するにはどうすればいいですか? | 如何确保我下载的压缩包没有损坏？ | 내려받은 아카이브가 손상되지 않았는지 어떻게 확인하나요?
Does Folder Inspection modify or move files? | フォルダ検査はファイルを変更または移動しますか? | 文件夹检查会修改或移动文件吗？ | 폴더 검사는 파일을 수정하거나 이동하나요?
Fast mode only compares file names and sizes inside the archive, so different content of the same size is not detected. Use Thorough mode to compare content too. | 高速モードはアーカイブ内のファイル名とサイズのみを比較するため、サイズが同じで内容が異なる場合は検出されません。内容も比較するには、詳細モードを使ってください。 | 快速模式只比较压缩包内的文件名和大小，因此大小相同但内容不同的文件不会被检测出来。如需同时比较内容，请使用详细模式。 | 빠른 모드는 아카이브 내부의 파일 이름과 크기만 비교하므로, 크기가 같고 내용이 다른 경우는 감지되지 않습니다. 내용까지 비교하려면 정밀 모드를 사용하세요.
No, unless you deliberately choose an output folder equal to the source (e.g. Import Text into the data folder). The app works on copies in the output folder. | いいえ。ただし、出力フォルダを元と同じフォルダに意図的に指定した場合(例: データフォルダへのテキストのインポート)は除きます。アプリは出力フォルダ内のコピーに対して処理を行います。 | 不会，除非您特意把输出文件夹设为与源文件夹相同（例如将文本导入到 data 文件夹）。应用只会处理输出文件夹中的副本。 | 아니요. 다만 출력 폴더를 의도적으로 원본과 같은 폴더로 지정한 경우(예: 텍스트를 data 폴더로 가져오기)는 예외입니다. 앱은 출력 폴더에 있는 복사본으로 작업합니다.
If it says a key is needed, fill the Key option. Pack Archive needs the _FuruArc_Siglus.meta created when unpacking; unpack the original Scene.pck first and edit the resulting folder (do not delete the .meta file). | キーが必要と表示された場合は、キーオプションに入力してください。アーカイブのパックには、展開時に作成された_FuruArc_Siglus.metaが必要です。まず元のScene.pckを展開し、できたフォルダを編集してください(.metaファイルは削除しないでください)。 | 如果提示需要密钥，请填写“密钥”选项。打包压缩包需要解包时生成的 _FuruArc_Siglus.meta；请先解包原始的 Scene.pck，再编辑生成的文件夹（不要删除 .meta 文件）。 | 키가 필요하다고 나오면 키 옵션에 입력하세요. 아카이브 묶기에는 풀 때 만들어진 _FuruArc_Siglus.meta가 필요합니다. 먼저 원본 Scene.pck를 풀고 생성된 폴더를 편집하세요(.meta 파일은 삭제하지 마세요).
Contact the developer via Settings tab > About (email or Github). | 設定タブ > アプリについて(EメールまたはGithub)から開発者に連絡してください。 | 请通过“设置”标签页 > 关于（电子邮件或 Github）联系开发者。 | 설정 탭 > 정보(이메일 또는 Github)에서 개발자에게 문의하세요.
Run RPGM Tools > Plugin Manager > Plugin Checker: look for enabled plugins whose file is missing, duplicate names, and @base/order warnings. Restore from the .bak backup in the output folder, or compare with the original plugins.js using the plugins.js Comparer. After editing plugin texts, make sure quotes and special characters are still valid. | RPGMツール > プラグインマネージャー > プラグインチェッカーを実行してください。ファイルが見つからない有効なプラグイン、重複した名前、@base/順序の警告を確認します。出力フォルダの.bakバックアップから復元するか、plugins.js比較ツールで元のplugins.jsと比較してください。プラグインのテキストを編集した後は、引用符や特殊文字が正しいままか確認してください。 | 运行 RPGM 工具 > 插件管理器 > 插件检查器：查看已启用但文件缺失的插件、重复的名称，以及 @base/顺序警告。可以从输出文件夹中的 .bak 备份恢复，或用 plugins.js 对比器与原始 plugins.js 对比。编辑插件文本后，请确认引号和特殊字符仍然有效。 | RPGM 도구 > 플러그인 관리자 > 플러그인 검사기를 실행하세요. 파일이 없는 활성화된 플러그인, 중복된 이름, @base/순서 경고를 확인합니다. 출력 폴더의 .bak 백업에서 복원하거나, plugins.js 비교 도구로 원본 plugins.js와 비교하세요. 플러그인 텍스트를 편집한 뒤에는 따옴표와 특수 문자가 여전히 올바른지 확인하세요.
The XOR key may be wrong. Enter the key (hex) manually in the archive options, or use Check Integrity to see which files are affected. | XORキーが間違っている可能性があります。アーカイブオプションでキー(16進数)を手動入力するか、「整合性チェック」でどのファイルが影響を受けているか確認してください。 | XOR 密钥可能不正确。请在压缩包选项中手动输入密钥（十六进制），或使用“完整性检查”查看哪些文件受到影响。 | XOR 키가 잘못되었을 수 있습니다. 아카이브 옵션에 키(16진수)를 직접 입력하거나, "무결성 검사"로 어떤 파일이 영향을 받는지 확인하세요.
Run Translation Scan: look at the Control codes differ and Lines too long categories, then fix them in the Translation Editor (auto wrap). | 翻訳スキャンを実行し、「制御コードが異なる」と「行が長すぎる」の分類を確認して、翻訳エディター(自動折り返し)で修正してください。 | 运行翻译扫描：查看“控制码不一致”和“行过长”分类，然后在翻译编辑器中修复（自动换行）。 | 번역 스캔을 실행하여 "제어 코드가 다름"과 "줄이 너무 김" 분류를 확인한 뒤 번역 편집기(자동 줄 바꿈)에서 수정하세요.
Extracted output can be several times larger than the archive. Free some space, or use Select Files so only the needed files are extracted. | 展開された出力は、アーカイブの数倍の大きさになることがあります。空き容量を確保するか、「ファイルを選択」で必要なファイルだけを展開してください。 | 解包后的输出可能比压缩包大数倍。请腾出一些空间，或使用“选择文件”，只解包需要的文件。 | 풀린 출력은 아카이브보다 몇 배 클 수 있습니다. 공간을 확보하거나 "파일 선택"으로 필요한 파일만 푸세요.
Restart the app and repeat the steps. If it still happens, send it via About > Report a Problem with the log attached. | アプリを再起動して、手順をやり直してください。それでも解決しない場合は、アプリについて > 問題を報告からログを添付して送信してください。 | 重启应用并重复这些步骤。如果仍然出现，请通过 关于 > 报告问题 发送，并附上日志。 | 앱을 다시 시작하고 단계를 반복하세요. 그래도 문제가 계속되면 정보 > 문제 신고를 통해 로그를 첨부하여 보내 주세요.
VN Tools > Pack Archive | VNツール > アーカイブのパック | VN 工具 > 打包压缩包 | VN 도구 > 아카이브 묶기
"""

    const val T8 = """
Finds the game encryption key.\n• Open Key Finder on the main menu (or the Key Finder item in the Siglus Engine, Kirikiri, CatSystem 2, EntisGLS and RPGM MV/MZ engine menus).\n• Pick the game folder, then press Analyze.\n• Result: the key, the file it was found in, its status (Verified or Candidate) and the list of files encrypted with that key (50 per page). Press Copy key and paste it into the Key option of Unpack/Pack Archive.\n• Supported: Siglus Engine (recovered from Scene.pck), RPGM MV/MZ (System.json or PNG header), Kirikiri XP3 (1-byte XOR key). Keys that are obfuscated or assembled at run time cannot be found unless the data itself gives a hint.\n• A .txt report export is at the bottom of the results. | ゲームの暗号化キーを探します。\n• メインメニューの「キーファインダー」を開きます(またはSiglus Engine、Kirikiri、CatSystem 2、EntisGLS、RPGM MV/MZの各エンジンメニューにある「キーファインダー」項目)。\n• ゲームフォルダを選び、「解析」を押します。\n• 結果: キー、見つかったファイル、ステータス(検証済みまたは候補)、そのキーで暗号化されたファイルの一覧(1ページ50件)が表示されます。「キーをコピー」を押して、アーカイブの展開/パックの「キー」オプションに貼り付けます。\n• 対応: Siglus Engine(Scene.pckから復元)、RPGM MV/MZ(System.jsonまたはPNGヘッダー)、Kirikiri XP3(1バイトのXORキー)。難読化されたキーや実行時に組み立てられるキーは、データ自体にヒントがない限り見つけられません。\n• 結果の下部から.txtレポートをエクスポートできます。 | 查找游戏的加密密钥。\n• 在主菜单中打开“密钥查找器”（或 Siglus Engine、Kirikiri、CatSystem 2、EntisGLS 和 RPGM MV/MZ 引擎菜单中的“密钥查找器”项）。\n• 选择游戏文件夹，然后点击“分析”。\n• 结果：密钥、找到该密钥的文件、状态（已验证或候选）以及使用该密钥加密的文件列表（每页 50 个）。点击“复制密钥”，并粘贴到解包/打包压缩包的“密钥”选项中。\n• 支持：Siglus Engine（从 Scene.pck 中恢复）、RPGM MV/MZ（System.json 或 PNG 文件头）、Kirikiri XP3（1 字节 XOR 密钥）。经过混淆或在运行时才拼装的密钥无法找到，除非数据本身有线索。\n• 结果底部可导出 .txt 报告。 | 게임의 암호화 키를 찾습니다.\n• 메인 메뉴에서 "키 파인더"를 엽니다(또는 Siglus Engine, Kirikiri, CatSystem 2, EntisGLS, RPGM MV/MZ 엔진 메뉴의 "키 파인더" 항목).\n• 게임 폴더를 선택한 다음 "분석"을 누릅니다.\n• 결과: 키, 키가 발견된 파일, 상태(검증됨 또는 후보), 그리고 해당 키로 암호화된 파일 목록(페이지당 50개)이 표시됩니다. "키 복사"를 누른 뒤 아카이브 풀기/묶기의 "키" 옵션에 붙여넣으세요.\n• 지원: Siglus Engine(Scene.pck에서 복구), RPGM MV/MZ(System.json 또는 PNG 헤더), Kirikiri XP3(1바이트 XOR 키). 난독화되었거나 실행 중에 조합되는 키는 데이터 자체에 단서가 없으면 찾을 수 없습니다.\n• 결과 하단에서 .txt 보고서를 내보낼 수 있습니다.
Takes part of a large file as a small file, e.g. to send as a sample.\n• Pick the source file, then the part to take: Start, Middle (from the offset you enter) or End.\n• Enter the amount to take and its unit (B, KB or MB). In Middle mode the start offset uses the same unit.\n• The result is saved to the Output Folder (follows the Default Output Folder if set). The source file is not changed. | 大きなファイルの一部を小さなファイルとして取り出します(サンプルとして送る場合など)。\n• 元のファイルを選び、取り出す部分を選びます: 先頭、中間(入力したオフセットから)、または末尾。\n• 取り出す量と単位(B、KB、MB)を入力します。中間モードでは、開始オフセットも同じ単位です。\n• 結果は出力フォルダに保存されます(設定されている場合は「デフォルトの出力フォルダ」に従います)。元のファイルは変更されません。 | 从大文件中截取一部分作为小文件，例如用来发送样本。\n• 选择源文件，然后选择要截取的部分：开头、中间（从您输入的偏移量开始）或结尾。\n• 输入要截取的大小及其单位（B、KB 或 MB）。在“中间”模式下，起始偏移量使用相同的单位。\n• 结果会保存到输出文件夹（如果设置了“默认输出文件夹”，则跟随该设置）。源文件不会被更改。 | 큰 파일의 일부를 작은 파일로 가져옵니다(예: 샘플로 보낼 때).\n• 원본 파일을 선택한 다음 가져올 부분을 선택합니다: 시작, 중간(입력한 오프셋부터) 또는 끝.\n• 가져올 양과 단위(B, KB 또는 MB)를 입력합니다. 중간 모드에서는 시작 오프셋도 같은 단위를 사용합니다.\n• 결과는 출력 폴더에 저장됩니다("기본 출력 폴더"가 설정되어 있으면 그 설정을 따릅니다). 원본 파일은 변경되지 않습니다.
Renames many files in one folder at once.\n• Pick the folder, choose this folder only or including subfolders, then (optionally) enter the extensions to process, e.g. png, jpg.\n• Choose a rule: Find & Replace (on the name without extension), Number Pattern (a pattern with {nama} and {no}; start number, digit count, numbering restarts in each folder), Prefix/Suffix, or Fix Garbled Names. Letters can be made lowercase or uppercase. The file extension is always kept.\n• Fix Garbled Names repairs file names garbled (e.g. ƒXƒNƒŠƒvƒg) by a wrong encoding when extracting archives: pick the encoding the names were wrongly read as and the encoding they should be (Shift-JIS, GBK, Big5, EUC-KR, UTF-8). Folder names are not repaired.\n• The preview shows old and new names, 50 files per page (use ‹ ›), with a search box that filters the view by old name, new name or folder. Names that clash or are invalid are marked red and the Rename button stays disabled until fixed.\n• After applying, the Undo button restores the previous names. | 1つのフォルダ内の多数のファイルの名前を一括で変更します。\n• フォルダを選び、このフォルダのみかサブフォルダを含めるかを選んで、(任意で)処理する拡張子(例: png, jpg)を入力します。\n• ルールを選びます: 検索と置換(拡張子を除いた名前が対象)、連番パターン({nama}と{no}を使ったパターン。開始番号、桁数。番号はフォルダごとに振り直されます)、接頭辞/接尾辞、または文字化けした名前の修復。英字は小文字または大文字にできます。ファイルの拡張子は常に保持されます。\n• 「文字化けした名前の修復」は、アーカイブ展開時に誤ったエンコードで文字化けしたファイル名(例: ƒXƒNƒŠƒvƒg)を修復します。名前が誤って読み取られたエンコードと、本来のエンコード(Shift-JIS、GBK、Big5、EUC-KR、UTF-8)を選びます。フォルダ名は修復されません。\n• プレビューには変更前と変更後の名前が1ページ50件で表示され(‹ › で移動)、検索ボックスで変更前の名前、変更後の名前、フォルダのいずれかで絞り込めます。重複した名前や無効な名前は赤で表示され、修正するまで「名前を変更」ボタンは無効のままです。\n• 適用後は、「元に戻す」ボタンで以前の名前に戻せます。 | 一次性批量重命名同一文件夹中的多个文件。\n• 选择文件夹，选择仅此文件夹或包含子文件夹，然后（可选）输入要处理的扩展名，例如 png, jpg。\n• 选择规则：查找和替换（针对不含扩展名的名称）、编号模式（使用 {nama} 和 {no} 的模式；起始编号、位数，每个文件夹重新开始编号）、前缀/后缀，或修复乱码文件名。字母可转换为小写或大写。文件扩展名始终保留。\n• “修复乱码文件名”用于修复解包时因编码错误而出现乱码的文件名（例如 ƒXƒNƒŠƒvƒg）：选择名称被错误读取时使用的编码，以及正确的编码（Shift-JIS、GBK、Big5、EUC-KR、UTF-8）。文件夹名称不会被修复。\n• 预览会显示旧名称和新名称，每页 50 个文件（使用 ‹ ›），并带有搜索框，可按旧名称、新名称或文件夹筛选。冲突或无效的名称会标为红色，在修复之前“重命名”按钮保持禁用。\n• 应用后，可用“撤销”按钮恢复之前的名称。 | 한 폴더 안의 여러 파일 이름을 한 번에 바꿉니다.\n• 폴더를 선택하고, 이 폴더만 할지 하위 폴더를 포함할지 고른 다음, (선택 사항으로) 처리할 확장자를 입력합니다(예: png, jpg).\n• 규칙을 선택합니다: 찾아 바꾸기(확장자를 제외한 이름 기준), 번호 패턴({nama}와 {no}를 사용하는 패턴, 시작 번호, 자릿수, 번호는 폴더마다 다시 시작), 접두사/접미사, 또는 깨진 이름 고치기. 영문자는 소문자나 대문자로 바꿀 수 있습니다. 파일 확장자는 항상 유지됩니다.\n• "깨진 이름 고치기"는 아카이브를 풀 때 잘못된 인코딩으로 깨진 파일 이름(예: ƒXƒNƒŠƒvƒg)을 복구합니다. 이름이 잘못 읽힌 인코딩과 원래 인코딩(Shift-JIS, GBK, Big5, EUC-KR, UTF-8)을 선택하세요. 폴더 이름은 복구되지 않습니다.\n• 미리보기에는 이전 이름과 새 이름이 페이지당 50개 파일로 표시되며(‹ › 사용), 검색 상자로 이전 이름, 새 이름 또는 폴더를 기준으로 걸러 볼 수 있습니다. 충돌하거나 유효하지 않은 이름은 빨간색으로 표시되며, 해결할 때까지 "이름 바꾸기" 버튼은 비활성 상태로 유지됩니다.\n• 적용 후에는 "되돌리기" 버튼으로 이전 이름을 복원할 수 있습니다.
All supported engines (A–Z). Tap one for Unpack/Pack specific to that engine and its script tools. NeXAS (.pac): list/extract/pack (index Huffman+XOR, zlib) and .bin script text; LZSS/zstd variants are not supported yet.\n• Engine names: Adv32 (Circus), FVP (Favorite) and Softpal ADV System use the engine name. Escu:de and HexenHaus still use the developer name because their engine name is unknown. Circus has no other engine: older titles use Adv32, newer ones use Kirikiri or NeXAS (use that engine's menu).\n• AGE (Eushully): open an .ALF file and pick the "Index file" (SYS4INI.BIN / SYS5INI.BIN / .AAI from the same game folder) in the options; Pack rebuilds one ALF (a new SYS4INI.BIN is saved next to it). Shiina Rio: WARC 1.1 only (other versions use per-title encryption), Pack writes stored entries. Unity: UnityFS bundles (.unity3d, .bundle), LZMA/LZ4 are read; packing writes an uncompressed bundle; encrypted bundles and the objects inside (SerializedFile) are not processed. | 対応しているすべてのエンジン(A~Z)です。タップすると、そのエンジン専用の展開/パックとスクリプトツールが開きます。NeXAS (.pac): 一覧表示/展開/パック(インデックスはHuffman+XOR、zlib)と.binスクリプトテキストに対応。LZSS/zstd系は未対応です。\n• エンジン名: Adv32 (Circus)、FVP (Favorite)、Softpal ADV Systemはエンジン名を使っています。Escu:deとHexenHausは、エンジン名が不明なため開発元の名前のままです。Circusに他のエンジンはありません。古い作品はAdv32、新しい作品はKirikiriまたはNeXASを使っています(そのエンジンのメニューを使ってください)。\n• AGE (Eushully): .ALFファイルを開き、オプションで同じゲームフォルダの「インデックスファイル」(SYS4INI.BIN / SYS5INI.BIN / .AAI) を選びます。パックは1つのALFを再構築します(新しいSYS4INI.BINが隣に保存されます)。Shiina Rio: WARC 1.1のみ(他のバージョンはタイトルごとの暗号化)、パックは無圧縮エントリを書き込みます。Unity: UnityFSバンドル(.unity3d、.bundle)、LZMA/LZ4を読み取り、パックは無圧縮バンドルを作成します。暗号化バンドルと内部オブジェクト(SerializedFile)は処理しません。 | 所有支持的引擎（A–Z）。点击某个引擎可进入该引擎专用的解包/打包及其脚本工具。NeXAS (.pac)：列出/提取/打包（索引为 Huffman+XOR，zlib）以及 .bin 脚本文本；暂不支持 LZSS/zstd 变体。\n• 引擎名称：Adv32 (Circus)、FVP (Favorite) 和 Softpal ADV System 使用引擎名称。Escu:de 和 HexenHaus 因为引擎名称未知，仍使用开发商名称。Circus 没有其他引擎：较早的作品使用 Adv32，较新的使用 Kirikiri 或 NeXAS（请使用该引擎的菜单）。\n• AGE (Eushully)：打开 .ALF 文件，并在选项中选择同一游戏文件夹的“索引文件”(SYS4INI.BIN / SYS5INI.BIN / .AAI)；打包会重建一个 ALF（新的 SYS4INI.BIN 保存在旁边）。Shiina Rio：仅支持 WARC 1.1（其他版本使用按游戏区分的加密），打包会写入未压缩条目。Unity：UnityFS 包（.unity3d、.bundle），可读取 LZMA/LZ4；打包会生成未压缩的包；加密包及其内部对象（SerializedFile）不会处理。 | 지원되는 모든 엔진(A–Z)입니다. 하나를 탭하면 해당 엔진 전용 풀기/묶기와 스크립트 도구로 이동합니다. NeXAS (.pac): 목록/추출/묶기(인덱스는 Huffman+XOR, zlib) 및 .bin 스크립트 텍스트를 지원하며, LZSS/zstd 변형은 아직 지원하지 않습니다.\n• 엔진 이름: Adv32 (Circus), FVP (Favorite), Softpal ADV System은 엔진 이름을 사용합니다. Escu:de와 HexenHaus는 엔진 이름을 알 수 없어서 여전히 개발사 이름을 사용합니다. Circus에는 다른 엔진이 없습니다. 오래된 작품은 Adv32를, 최신 작품은 Kirikiri 또는 NeXAS를 사용합니다(해당 엔진의 메뉴를 사용하세요).\n• AGE (Eushully): .ALF 파일을 열고 옵션에서 같은 게임 폴더의 "인덱스 파일"(SYS4INI.BIN / SYS5INI.BIN / .AAI)을 선택하세요. 묶기는 ALF 하나를 다시 만들고 새 SYS4INI.BIN을 옆에 저장해요. Shiina Rio: WARC 1.1만 지원하며(다른 버전은 타이틀별 암호화), 묶기는 무압축 항목을 써요. Unity: UnityFS 번들(.unity3d, .bundle)이며 LZMA/LZ4를 읽고, 묶기는 무압축 번들을 만들어요. 암호화된 번들과 내부 오브젝트(SerializedFile)는 처리하지 않아요.
• Export Save turns a save file into editable JSON, Import Save turns it back.\n• Value Editor edits gold, characters, items, variables and switches directly in a save. | • 「セーブをエクスポート」はセーブファイルを編集可能なJSONにし、「セーブをインポート」で元に戻します。\n• 「値エディター」では、所持金、キャラクター、アイテム、変数、スイッチをセーブ内で直接編集できます。 | • “导出存档”可将存档文件转为可编辑的 JSON，“导入存档”可将其转回。\n• “数值编辑器”可直接在存档中编辑金币、角色、物品、变量和开关。 | • "세이브 내보내기"는 세이브 파일을 편집 가능한 JSON으로 바꾸고, "세이브 가져오기"는 다시 되돌립니다.\n• "값 편집기"에서는 골드, 캐릭터, 아이템, 변수, 스위치를 세이브에서 직접 편집할 수 있습니다.
Contains seven tools, all offline, in this order: File Inspection, Folder Inspection, Compare Files, Hex Viewer, Format Test, Duplicate File Finder and Translation Scan. At the bottom of each report, a button copies the report or exports it to a .txt file. | 7つのツールがあり、すべてオフラインで動作します。順番は、ファイル検査、フォルダー検査、ファイル比較、Hex ビューア、フォーマットテスト、重複ファイル検出、翻訳スキャンです。レポートの下部にあるボタンで、レポートをコピーするか .txt ファイルにエクスポートできます。 | 包含七个工具，全部离线运行，顺序为：文件检查、文件夹检查、文件比较、十六进制查看器、格式测试、重复文件查找和翻译扫描。报告底部有一个按钮，可复制报告或将其导出为 .txt 文件。 | 오프라인으로 동작하는 일곱 가지 도구가 다음 순서로 있습니다: 파일 검사, 폴더 검사, 파일 비교, Hex 뷰어, 포맷 테스트, 중복 파일 찾기, 번역 스캔. 보고서 하단의 버튼으로 보고서를 복사하거나 .txt 파일로 내보낼 수 있습니다.
Pick File A (old) and File B (new) of the same kind.\n• Two archives: files added, changed, removed and same, with filter and search. Fast mode compares names and sizes, Thorough mode also compares the content of same-size files (slower).\n• Two scripts/text files: number of added and removed lines (line order is ignored).\n• Two translation files: new, removed entries, changed originals and changed translations.\n• Other binary files: compared by size and hash. | 同じ種類のファイルA(古い方)とファイルB(新しい方)を選びます。\n• 2つのアーカイブ: 追加、変更、削除、同一のファイルを、フィルターと検索付きで表示します。高速モードは名前とサイズを比較し、詳細モードはサイズが同じファイルの内容も比較します(時間がかかります)。\n• 2つのスクリプト/テキストファイル: 追加された行数と削除された行数(行の順序は無視されます)。\n• 2つの翻訳ファイル: 新規、削除されたエントリ、変更された原文、変更された訳文。\n• その他のバイナリファイル: サイズとハッシュで比較します。 | 选择同类型的文件 A（旧）和文件 B（新）。\n• 两个压缩包：显示新增、已更改、已删除和相同的文件，支持筛选和搜索。快速模式比较名称和大小，详细模式还会比较大小相同的文件的内容（较慢）。\n• 两个脚本/文本文件：新增和删除的行数（忽略行的顺序）。\n• 两个翻译文件：新增、删除的条目，原文变更和译文变更。\n• 其他二进制文件：按大小和哈希值比较。 | 같은 종류의 파일 A(이전)와 파일 B(새것)를 선택합니다.\n• 아카이브 두 개: 추가, 변경, 삭제, 동일한 파일을 필터와 검색과 함께 보여줍니다. 빠른 모드는 이름과 크기를 비교하고, 정밀 모드는 크기가 같은 파일의 내용까지 비교합니다(더 느림).\n• 스크립트/텍스트 파일 두 개: 추가된 줄 수와 삭제된 줄 수(줄 순서는 무시됨).\n• 번역 파일 두 개: 새 항목, 삭제된 항목, 변경된 원문, 변경된 번역.\n• 기타 바이너리 파일: 크기와 해시로 비교합니다.
• Always keep a copy of the original archive or folder before overwriting.\n• For big archives keep the screen on or enable background processing.\n• If extracted file names look garbled, change the filename encoding (Shift-JIS, UTF-8, GBK, etc.). | • 上書きする前に、元のアーカイブまたはフォルダのコピーを必ず保管してください。\n• 大きなアーカイブでは、画面をオンのままにするか、バックグラウンド処理を有効にしてください。\n• 展開したファイル名が文字化けしている場合は、ファイル名のエンコード(Shift-JIS、UTF-8、GBKなど)を変更してください。 | • 覆盖之前，务必保留原始压缩包或文件夹的副本。\n• 处理大型压缩包时，请保持屏幕常亮或启用后台处理。\n• 如果解包出的文件名出现乱码，请更改文件名编码（Shift-JIS、UTF-8、GBK 等）。 | • 덮어쓰기 전에 항상 원본 아카이브나 폴더의 사본을 보관하세요.\n• 큰 아카이브는 화면을 켜 두거나 백그라운드 처리를 활성화하세요.\n• 풀린 파일 이름이 깨져 보이면 파일 이름 인코딩(Shift-JIS, UTF-8, GBK 등)을 변경하세요.
By the signature (magic bytes) at the start of the file, and for formats without one by checking the structure. If it is not recognised, try Engine List when you know the engine. | ファイル先頭のシグネチャ(マジックバイト)で判別し、シグネチャのない形式は構造を調べて判別します。認識されない場合は、エンジンがわかっていれば「エンジン一覧」を試してください。 | 通过文件开头的签名（魔数）识别；对于没有签名的格式，则检查其结构。如果无法识别，且您知道游戏使用的引擎，请尝试“引擎列表”。 | 파일 시작 부분의 시그니처(매직 바이트)로 인식하며, 시그니처가 없는 형식은 구조를 확인하여 인식합니다. 인식되지 않으면 엔진을 알고 있을 때 "엔진 목록"을 사용해 보세요.
Some games disguise archive contents with a single-byte XOR. The app tries to detect it; if that fails, enter the key (hex) manually. | 一部のゲームは、1バイトのXORでアーカイブの内容を偽装しています。アプリは検出を試みますが、失敗した場合はキー(16進数)を手動で入力してください。 | 有些游戏用单字节 XOR 伪装压缩包内容。应用会尝试检测；如果失败，请手动输入密钥（十六进制）。 | 일부 게임은 1바이트 XOR로 아카이브 내용을 위장합니다. 앱이 이를 감지하려고 시도하며, 실패하면 키(16진수)를 직접 입력하세요.
Unpack the script archive → Export Script Text → translate → Import Script Text → Pack Archive if the game reads from an archive (or put the files in the game folder). | スクリプトアーカイブを展開 → スクリプトテキストをエクスポート → 翻訳 → スクリプトテキストをインポート → ゲームがアーカイブから読み込む場合はアーカイブをパック(またはファイルをゲームフォルダに置きます)。 | 解包脚本压缩包 → 导出脚本文本 → 翻译 → 导入脚本文本 → 如果游戏从压缩包读取，则打包压缩包（或者将文件放入游戏文件夹）。 | 스크립트 아카이브 풀기 → 스크립트 텍스트 내보내기 → 번역 → 스크립트 텍스트 가져오기 → 게임이 아카이브에서 읽는 경우 아카이브 묶기(또는 파일을 게임 폴더에 넣으세요).
In File Inspection press Compute Checksum, then paste the hash (CRC32, MD5 or SHA-256) from the source site into the Match field. A ✓ appears when it matches. If the source gives no hash, use Check Integrity. | 「ファイル検査」で「チェックサムを計算」を押し、配布元サイトのハッシュ(CRC32、MD5、SHA-256)を「照合」欄に貼り付けます。一致すると✓が表示されます。配布元がハッシュを提供していない場合は、「整合性チェック」を使ってください。 | 在“压缩包和脚本检查”中点击“计算校验和”，然后把来源网站提供的哈希值（CRC32、MD5 或 SHA-256）粘贴到“匹配”栏。匹配时会出现 ✓。如果来源没有提供哈希值，请使用“完整性检查”。 | "파일 검사"에서 "체크섬 계산"을 누른 다음, 배포처 사이트의 해시(CRC32, MD5 또는 SHA-256)를 "일치 확인" 입력란에 붙여넣으세요. 일치하면 ✓가 나타납니다. 배포처에서 해시를 제공하지 않으면 "무결성 검사"를 사용하세요.
No. All inspections are read-only. Nothing in the folder is changed. | いいえ。すべての検査は読み取り専用で、フォルダ内のものは何も変更されません。 | 不会。所有检查都是只读的，文件夹中的任何内容都不会被更改。 | 아니요. 모든 검사는 읽기 전용이며 폴더의 어떤 것도 변경되지 않습니다.
What is in the .txt report and where can I open it? | .txtレポートには何が含まれ、どこで開けますか? | .txt 报告里有什么内容，在哪里可以打开？ | .txt 보고서에는 무엇이 들어 있고 어디서 열 수 있나요?
What is Check Integrity and why is it slow? | 整合性チェックとは何ですか?なぜ時間がかかるのですか? | 什么是完整性检查？为什么很慢？ | 무결성 검사란 무엇이며 왜 느린가요?
Why is my game not recognised or fails to unpack? | ゲームが認識されない、または展開に失敗するのはなぜですか? | 为什么我的游戏无法识别或解包失败？ | 내 게임이 인식되지 않거나 풀기에 실패하는 이유는 무엇인가요?
Unpacked content is garbage because of the key | キーのせいで展開した内容が文字化けしている | 由于密钥问题，解包出的内容是乱码 | 키 때문에 풀린 내용이 깨져 있음
"Archive truncated" or the index cannot be read | 「アーカイブが途中で切れています」と表示される、またはインデックスを読み取れない | “压缩包被截断”或无法读取索引 | "아카이브가 잘렸습니다" 또는 인덱스를 읽을 수 없음
RPGM images or audio will not open after decryption | 復号後にRPGMの画像や音声が開けない | 解密后 RPGM 图片或音频无法打开 | 복호화 후 RPGM 이미지나 오디오가 열리지 않음
The process stops when the screen turns off or the app is closed | 画面が消灯したりアプリを閉じたりすると処理が止まる | 屏幕熄灭或应用被关闭时，处理会停止 | 화면이 꺼지거나 앱을 닫으면 작업이 중단됨
Check Integrity reports corrupt files | 整合性チェックで破損したファイルが報告された | 完整性检查报告有文件损坏 | 무결성 검사에서 손상된 파일이 보고됨
{0} ignored | {0} 件を無視 | 已忽略 {0} 项 | {0}개 무시됨
Tidak bisa membuka file | ファイルを開けません | 无法打开文件 | 파일을 열 수 없습니다
Engine yang didukung | 対応エンジン | 支持的引擎 | 지원되는 엔진
Supported engine | 対応エンジン | 支持的引擎 | 지원되는 엔진
Laporan Pemeriksaan Folder | フォルダ検査レポート | 文件夹检查报告 | 폴더 검사 보고서
Folder Inspection Report | フォルダ検査レポート | 文件夹检查报告 | 폴더 검사 보고서
Isi folder | フォルダの内容 | 文件夹内容 | 폴더 내용
File terbesar:\n | 最大のファイル:\n | 最大的文件:\n | 가장 큰 파일:\n
Largest files:\n | 最大のファイル:\n | 最大的文件:\n | 가장 큰 파일:\n
Engine terdeteksi:\n | 検出されたエンジン:\n | 检测到的引擎:\n | 감지된 엔진:\n
Detected engines:\n | 検出されたエンジン:\n | 检测到的引擎:\n | 감지된 엔진:\n
Daftar file | ファイル一覧 | 文件列表 | 파일 목록
Jenis kedua file berbeda: satu arsip, satu bukan arsip. | 2つのファイルの種類が異なります。一方はアーカイブ、もう一方はアーカイブではありません。 | 两个文件的类型不同：一个是压缩包，另一个不是。 | 두 파일의 종류가 다릅니다. 하나는 아카이브이고 다른 하나는 아카이브가 아닙니다.
The two files are of different kinds: one is an archive, the other is not. | 2つのファイルの種類が異なります。一方はアーカイブ、もう一方はアーカイブではありません。 | 两个文件的类型不同：一个是压缩包，另一个不是。 | 두 파일의 종류가 다릅니다. 하나는 아카이브이고 다른 하나는 아카이브가 아닙니다.
Laporan Bandingkan Pemeriksaan | 検査比較レポート | 检查对比报告 | 검사 비교 보고서
Comparison Report | 比較レポート | 对比报告 | 비교 보고서
teliti (isi dibandingkan) | 詳細（内容を比較） | 精确（比较内容） | 정밀(내용 비교)
thorough (content compared) | 詳細（内容を比較） | 精确（比较内容） | 정밀(내용 비교)
cepat (nama dan ukuran) | 高速（名前とサイズ） | 快速（名称和大小） | 빠름(이름과 크기)
fast (name and size) | 高速（名前とサイズ） | 快速（名称和大小） | 빠름(이름과 크기)
Baris ditambah | 追加された行 | 新增的行 | 추가된 줄
Added lines | 追加された行 | 新增的行 | 추가된 줄
Baris hilang | 削除された行 | 删除的行 | 삭제된 줄
Removed lines | 削除された行 | 删除的行 | 삭제된 줄
HASIL: kedua file identik\n | 結果: 2つのファイルは同一です\n | 结果：两个文件完全相同\n | 결과: 두 파일이 동일합니다\n
RESULT: both files are identical\n | 結果: 2つのファイルは同一です\n | 结果：两个文件完全相同\n | 결과: 두 파일이 동일합니다\n
HASIL: kedua file berbeda\n | 結果: 2つのファイルは異なります\n | 结果：两个文件不同\n | 결과: 두 파일이 다릅니다\n
RESULT: the files differ\n | 結果: 2つのファイルは異なります\n | 结果：两个文件不同\n | 결과: 두 파일이 다릅니다\n
File terlalu besar untuk dipindai. | ファイルが大きすぎてスキャンできません。 | 文件过大，无法扫描。 | 파일이 너무 커서 스캔할 수 없습니다.
File too large to scan. | ファイルが大きすぎてスキャンできません。 | 文件过大，无法扫描。 | 파일이 너무 커서 스캔할 수 없습니다.
Tidak ada entri terjemahan. Pilih hasil ekspor (CSV/TXT/JSON) dari FuruArc. | 翻訳エントリがありません。FuruArcで書き出した結果（CSV/TXT/JSON）を選んでください。 | 没有翻译条目。请选择由 FuruArc 导出的结果（CSV/TXT/JSON）。 | 번역 항목이 없습니다. FuruArc에서 내보낸 결과(CSV/TXT/JSON)를 선택하세요.
No translation entries found. Pick an export (CSV/TXT/JSON) made by FuruArc. | 翻訳エントリがありません。FuruArcで書き出した結果（CSV/TXT/JSON）を選んでください。 | 没有翻译条目。请选择由 FuruArc 导出的结果（CSV/TXT/JSON）。 | 번역 항목이 없습니다. FuruArc에서 내보낸 결과(CSV/TXT/JSON)를 선택하세요.
Ekstensi .{0} biasanya arsip engine: {1}, tetapi isinya tidak cocok dengan format yang didukung (mungkin terenkripsi khusus, terpotong, atau versi format belum didukung). Coba lewat Daftar Engine. | 拡張子 .{0} は通常 {1} のアーカイブですが、内容が対応フォーマットと一致しません（特殊な暗号化、破損、または未対応バージョンの可能性があります）。エンジン一覧から試してください。 | 扩展名 .{0} 通常是 {1} 引擎的压缩包，但内容与支持的格式不符（可能是特殊加密、文件被截断或格式版本尚不支持）。请尝试通过引擎列表打开。 | 확장자 .{0}은(는) 보통 {1} 엔진의 아카이브지만, 내용이 지원되는 형식과 맞지 않습니다(특수 암호화, 잘림 또는 미지원 버전일 수 있음). 엔진 목록에서 시도해 보세요.
The .{0} extension is usually an archive of: {1}, but the content does not match a supported format (maybe specially encrypted, truncated or an unsupported version). Try Engine List. | 拡張子 .{0} は通常 {1} のアーカイブですが、内容が対応フォーマットと一致しません（特殊な暗号化、破損、または未対応バージョンの可能性があります）。エンジン一覧から試してください。 | 扩展名 .{0} 通常是 {1} 引擎的压缩包，但内容与支持的格式不符（可能是特殊加密、文件被截断或格式版本尚不支持）。请尝试通过引擎列表打开。 | 확장자 .{0}은(는) 보통 {1} 엔진의 아카이브지만, 내용이 지원되는 형식과 맞지 않습니다(특수 암호화, 잘림 또는 미지원 버전일 수 있음). 엔진 목록에서 시도해 보세요.
Tidak bisa membaca file asli | 元のファイルを読み込めません | 无法读取原始文件 | 원본 파일을 읽을 수 없습니다
Format .ast tidak dikenali (posisi {0}) | .ast 形式を認識できません（位置 {0}） | 无法识别 .ast 格式（位置 {0}） | .ast 형식을 인식할 수 없습니다(위치 {0})
Bukan skrip .ast | .ast スクリプトではありません | 不是 .ast 脚本 | .ast 스크립트가 아닙니다
Parameter MP3 tidak didukung (rate {0}, {1} kbps) | MP3 のパラメータは未対応です（レート {0}、{1} kbps） | 不支持的 MP3 参数（采样率 {0}，{1} kbps） | 지원되지 않는 MP3 매개변수입니다(레이트 {0}, {1} kbps)
Gagal menyandikan MP3 (kode {0}) | MP3 のエンコードに失敗しました（コード {0}） | MP3 编码失败（代码 {0}） | MP3 인코딩에 실패했습니다(코드 {0})
Parameter Vorbis tidak didukung (rate {0}, {1} kbps) | Vorbis のパラメータは未対応です（レート {0}、{1} kbps） | 不支持的 Vorbis 参数（采样率 {0}，{1} kbps） | 지원되지 않는 Vorbis 매개변수입니다(레이트 {0}, {1} kbps)
Gagal menyiapkan analisis Vorbis | Vorbis 解析の準備に失敗しました | 准备 Vorbis 分析失败 | Vorbis 분석 준비에 실패했습니다
FLAC hanya mendukung mono/stereo di sini | ここでは FLAC はモノラル/ステレオのみ対応しています | 此处 FLAC 仅支持单声道/立体声 | 여기서는 FLAC이 모노/스테레오만 지원합니다
Sample rate FLAC tidak valid | FLAC のサンプルレートが無効です | FLAC 采样率无效 | FLAC 샘플 레이트가 올바르지 않습니다
DSC FORMAT 1.00 | DSC FORMAT 1.00 | DSC FORMAT 1.00 | DSC FORMAT 1.00
Bukan DSC | DSC ではありません | 不是 DSC | DSC가 아닙니다
Header DSC tidak valid | DSC ヘッダーが無効です | DSC 头无效 | DSC 헤더가 올바르지 않습니다
Tabel Huffman DSC tidak valid | DSC のハフマンテーブルが無効です | DSC 霍夫曼表无效 | DSC 허프만 테이블이 올바르지 않습니다
DSC terpotong | DSC が途中で切れています | DSC 数据被截断 | DSC가 잘려 있습니다
Kode DSC tidak valid | DSC のコードが無効です | DSC 编码无效 | DSC 코드가 올바르지 않습니다
Referensi DSC tidak valid | DSC の参照が無効です | DSC 引用无效 | DSC 참조가 올바르지 않습니다
DSC melebihi ukuran | DSC がサイズを超えています | DSC 超出大小 | DSC가 크기를 초과했습니다
Bukan skrip BGI | BGI スクリプトではありません | 不是 BGI 脚本 | BGI 스크립트가 아닙니다
Kepala BGI tidak valid | BGI ヘッダーが無効です | BGI 头无效 | BGI 헤더가 올바르지 않습니다
Skrip BGI tidak terbaca | BGI スクリプトを読み取れません | 无法读取 BGI 脚本 | BGI 스크립트를 읽을 수 없습니다
Bukan skrip BGI yang dikenali | 認識できる BGI スクリプトではありません | 不是可识别的 BGI 脚本 | 인식할 수 있는 BGI 스크립트가 아닙니다
Pointer string BGI di luar file | BGI の文字列ポインタがファイルの範囲外です | BGI 字符串指针超出文件范围 | BGI 문자열 포인터가 파일 범위를 벗어났습니다
Panjang kunci Blowfish harus 4..56 byte | Blowfish のキー長は 4～56 バイトである必要があります | Blowfish 密钥长度必须为 4..56 字节 | Blowfish 키 길이는 4~56바이트여야 합니다
bukan file CatScene | CatScene ファイルではありません | 不是 CatScene 文件 | CatScene 파일이 아닙니다
zlib tidak lengkap | zlib データが不完全です | zlib 数据不完整 | zlib 데이터가 불완전합니다
data terlalu kecil | データが小さすぎます | 数据过小 | 데이터가 너무 작습니다
header tidak valid | ヘッダーが無効です | 头无效 | 헤더가 올바르지 않습니다
penanda string {0} tidak valid | 文字列 {0} のマーカーが無効です | 字符串 {0} 的标记无效 | 문자열 {0}의 표식이 올바르지 않습니다
string {0} tidak berakhir | 文字列 {0} が終了していません | 字符串 {0} 未结束 | 문자열 {0}이(가) 끝나지 않았습니다
teks "{0}…" memuat huruf yang tidak ada di encoding {1} | テキスト「{0}…」に {1} エンコーディングにない文字が含まれています | 文本“{0}…”包含 {1} 编码中不存在的字符 | 텍스트 "{0}…"에 {1} 인코딩에 없는 문자가 있습니다
Data CRX terpotong | CRX データが途中で切れています | CRX 数据被截断 | CRX 데이터가 잘려 있습니다
Bukan gambar CRX yang didukung | 対応している CRX 画像ではありません | 不是受支持的 CRX 图像 | 지원되는 CRX 이미지가 아닙니다
Ukuran gambar CRX tidak valid | CRX 画像のサイズが無効です | CRX 图像大小无效 | CRX 이미지 크기가 올바르지 않습니다
Gambar terlalu besar ({0} x {1}) | 画像が大きすぎます（{0} x {1}） | 图像过大（{0} x {1}） | 이미지가 너무 큽니다({0} x {1})
Palet CRX terpotong | CRX パレットが途中で切れています | CRX 调色板被截断 | CRX 팔레트가 잘려 있습니다
CRX ini memakai kompresi Zstd (versi baru) yang belum didukung | この CRX は未対応の Zstd 圧縮（新バージョン）を使用しています | 此 CRX 使用了尚不支持的 Zstd 压缩（新版本） | 이 CRX는 아직 지원되지 않는 Zstd 압축(새 버전)을 사용합니다
CRX rusak: baris pertama memakai filter vertikal | CRX が破損しています：最初の行が垂直フィルターを使用しています | CRX 已损坏：第一行使用了垂直滤波器 | CRX 손상: 첫 줄이 수직 필터를 사용합니다
Bukan CRXD | CRXD ではありません | 不是 CRXD | CRXD가 아닙니다
CRXD ini merujuk selisih di file lain (CRXJ), belum didukung | この CRXD は別ファイル（CRXJ）の差分を参照しており、未対応です | 此 CRXD 引用其他文件（CRXJ）中的差分，尚不支持 | 이 CRXD는 다른 파일(CRXJ)의 차분을 참조하며 아직 지원되지 않습니다
Gambar basis tidak ditemukan: {0} (pilih folder yang memuat basisnya) | ベース画像が見つかりません：{0}（ベースを含むフォルダを選んでください） | 找不到基础图像：{0}（请选择包含基础图像的文件夹） | 기본 이미지를 찾을 수 없습니다: {0}(기본 이미지가 있는 폴더를 선택하세요)
Basis dan selisih berbeda format | ベースと差分でフォーマットが異なります | 基础图像与差分格式不同 | 기본 이미지와 차분의 형식이 다릅니다
Bukan file XPCM | XPCM ファイルではありません | 不是 XPCM 文件 | XPCM 파일이 아닙니다
Ukuran Ogg di header XPCM tidak valid | XPCM ヘッダー内の Ogg サイズが無効です | XPCM 头中的 Ogg 大小无效 | XPCM 헤더의 Ogg 크기가 올바르지 않습니다
Header XPCM terpotong | XPCM ヘッダーが途中で切れています | XPCM 头被截断 | XPCM 헤더가 잘려 있습니다
PCM mentah | 生の PCM | 原始 PCM | 원시 PCM
Ogg Vorbis | Ogg Vorbis | Ogg Vorbis | Ogg Vorbis
Data Ogg terpotong | Ogg データが途中で切れています | Ogg 数据被截断 | Ogg 데이터가 잘려 있습니다
Format audio tidak ada | オーディオ形式がありません | 没有音频格式 | 오디오 형식이 없습니다
Audio terlalu besar | オーディオが大きすぎます | 音频过大 | 오디오가 너무 큽니다
Data PCM terpotong | PCM データが途中で切れています | PCM 数据被截断 | PCM 데이터가 잘려 있습니다
Mode XPCM {0} ({1}) belum didukung | XPCM モード {0}（{1}）は未対応です | 尚不支持 XPCM 模式 {0}（{1}） | XPCM 모드 {0}({1})은(는) 아직 지원되지 않습니다
Format audio XPCM bukan PCM (tag {0}) | XPCM のオーディオ形式が PCM ではありません（タグ {0}） | XPCM 音频格式不是 PCM（标签 {0}） | XPCM 오디오 형식이 PCM이 아닙니다(태그 {0})
Bukan skrip Circus .mes | Circus の .mes スクリプトではありません | 不是 Circus .mes 脚本 | Circus .mes 스크립트가 아닙니다
Tabel offset Circus tidak valid | Circus のオフセットテーブルが無効です | Circus 偏移表无效 | Circus 오프셋 테이블이 올바르지 않습니다
Teks Circus tidak berakhir NUL | Circus のテキストが NUL で終わっていません | Circus 文本未以 NUL 结尾 | Circus 텍스트가 NUL로 끝나지 않습니다
Tidak ada teks | テキストがありません | 没有文本 | 텍스트가 없습니다
RPG Maker MV/MZ | RPG Maker MV/MZ | RPG Maker MV/MZ | RPG Maker MV/MZ
Kirikiri / Kirikiroid2 | Kirikiri / Kirikiroid2 | Kirikiri / Kirikiroid2 | Kirikiri / Kirikiroid2
File kosong (0 byte). | 空のファイルです（0 バイト）。 | 文件为空（0 字节）。 | 빈 파일입니다(0바이트).
Empty file (0 bytes). | 空のファイルです（0 バイト）。 | 文件为空（0 字节）。 | 빈 파일입니다(0바이트).
Nama file berisi # atau %, yang merusak alamat file di engine berbasis web. | ファイル名に # または % が含まれており、Web ベースのエンジンでファイルのアドレスが壊れます。 | 文件名包含 # 或 %，会破坏基于 Web 的引擎中的文件地址。 | 파일 이름에 # 또는 %가 있어 웹 기반 엔진에서 파일 주소가 깨집니다.
File name contains # or %, which breaks the file address in web-based engines. | ファイル名に # または % が含まれており、Web ベースのエンジンでファイルのアドレスが壊れます。 | 文件名包含 # 或 %，会破坏基于 Web 的引擎中的文件地址。 | 파일 이름에 # 또는 %가 있어 웹 기반 엔진에서 파일 주소가 깨집니다.
Ren'Py membaca spasi di nama gambar sebagai pemisah atribut, jadi nama aslinya tidak terbaca utuh. | Ren'Py は画像名のスペースを属性の区切りとして扱うため、元の名前が完全には読み取られません。 | Ren'Py 会把图像名称中的空格当作属性分隔符，因此无法完整读取原名称。 | Ren'Py는 이미지 이름의 공백을 속성 구분자로 읽기 때문에 원래 이름이 온전히 읽히지 않습니다.
Ren'Py treats spaces in image names as attribute separators, so the full name is not read as one. | Ren'Py は画像名のスペースを属性の区切りとして扱うため、元の名前が完全には読み取られません。 | Ren'Py 会把图像名称中的空格当作属性分隔符，因此无法完整读取原名称。 | Ren'Py는 이미지 이름의 공백을 속성 구분자로 읽기 때문에 원래 이름이 온전히 읽히지 않습니다.
Nama berisi spasi/karakter non-ASCII; di Android (huruf besar-kecil dibedakan) nama harus cocok persis dengan yang dirujuk game. | 名前にスペースまたは非 ASCII 文字が含まれています。Android（大文字と小文字を区別）では、ゲームが参照する名前と完全に一致する必要があります。 | 名称包含空格或非 ASCII 字符；在 Android 上（区分大小写）名称必须与游戏引用的名称完全一致。 | 이름에 공백 또는 비 ASCII 문자가 있습니다. Android(대소문자 구분)에서는 게임이 참조하는 이름과 정확히 일치해야 합니다.
Name has spaces or non-ASCII characters; on Android (case-sensitive) it must match exactly what the game refers to. | 名前にスペースまたは非 ASCII 文字が含まれています。Android（大文字と小文字を区別）では、ゲームが参照する名前と完全に一致する必要があります。 | 名称包含空格或非 ASCII 字符；在 Android 上（区分大小写）名称必须与游戏引用的名称完全一致。 | 이름에 공백 또는 비 ASCII 문자가 있습니다. Android(대소문자 구분)에서는 게임이 참조하는 이름과 정확히 일치해야 합니다.
.{0} tidak diputar {1}; hanya .ogg dan .m4a. | .{0} は {1} で再生されません。.ogg と .m4a のみです。 | {1} 不会播放 .{0}；仅支持 .ogg 和 .m4a。 | .{0}은(는) {1}에서 재생되지 않습니다. .ogg와 .m4a만 가능합니다.
.{0} is not played by {1}; only .ogg and .m4a. | .{0} は {1} で再生されません。.ogg と .m4a のみです。 | {1} 不会播放 .{0}；仅支持 .ogg 和 .m4a。 | .{0}은(는) {1}에서 재생되지 않습니다. .ogg와 .m4a만 가능합니다.
.{0} tidak termasuk format audio resmi {1} (Opus, Ogg Vorbis, MP3, WAV, FLAC). | .{0} は {1} の公式オーディオ形式（Opus、Ogg Vorbis、MP3、WAV、FLAC）に含まれません。 | .{0} 不属于 {1} 的官方音频格式（Opus、Ogg Vorbis、MP3、WAV、FLAC）。 | .{0}은(는) {1}의 공식 오디오 형식(Opus, Ogg Vorbis, MP3, WAV, FLAC)이 아닙니다.
.{0} is not an official {1} audio format (Opus, Ogg Vorbis, MP3, WAV, FLAC). | .{0} は {1} の公式オーディオ形式（Opus、Ogg Vorbis、MP3、WAV、FLAC）に含まれません。 | .{0} 不属于 {1} 的官方音频格式（Opus、Ogg Vorbis、MP3、WAV、FLAC）。 | .{0}은(는) {1}의 공식 오디오 형식(Opus, Ogg Vorbis, MP3, WAV, FLAC)이 아닙니다.
.{0} hanya jalan bila engine/plugin-nya mendukung; yang aman .ogg atau .wav. | .{0} はエンジン/プラグインが対応している場合のみ動作します。安全なのは .ogg または .wav です。 | .{0} 仅在引擎/插件支持时才能使用；稳妥的选择是 .ogg 或 .wav。 | .{0}은(는) 엔진/플러그인이 지원할 때만 동작합니다. 안전한 형식은 .ogg 또는 .wav입니다.
.{0} works only if the engine/plugin supports it; .ogg or .wav are safe. | .{0} はエンジン/プラグインが対応している場合のみ動作します。安全なのは .ogg または .wav です。 | .{0} 仅在引擎/插件支持时才能使用；稳妥的选择是 .ogg 或 .wav。 | .{0}은(는) 엔진/플러그인이 지원할 때만 동작합니다. 안전한 형식은 .ogg 또는 .wav입니다.
.{0} kurang lazim di {1}; yang aman .ogg, .m4a, atau .mp3. | .{0} は {1} ではあまり一般的ではありません。安全なのは .ogg、.m4a、.mp3 です。 | .{0} 在 {1} 中不太常见；稳妥的选择是 .ogg、.m4a 或 .mp3。 | .{0}은(는) {1}에서 흔하지 않습니다. 안전한 형식은 .ogg, .m4a, .mp3입니다.
"""

    const val T9 = """
.{0} is uncommon in {1}; .ogg, .m4a or .mp3 are safe. | .{0} は {1} ではあまり一般的ではありません。安全なのは .ogg、.m4a、.mp3 です。 | .{0} 在 {1} 中不太常见；稳妥的选择是 .ogg、.m4a 或 .mp3。 | .{0}은(는) {1}에서 흔하지 않습니다. 안전한 형식은 .ogg, .m4a, .mp3입니다.
Pasangan .{0} tidak ada. RPG Maker memakai .ogg di Windows/Android dan .m4a di iOS/Safari; tanpa pasangan, audio bisa diam di platform lain. | 対応する .{0} がありません。RPG Maker は Windows/Android では .ogg、iOS/Safari では .m4a を使うため、ペアがないと他のプラットフォームで音が出ないことがあります。 | 缺少对应的 .{0} 文件。RPG Maker 在 Windows/Android 上使用 .ogg，在 iOS/Safari 上使用 .m4a；缺少配对文件时，其他平台可能没有声音。 | 짝이 되는 .{0} 파일이 없습니다. RPG Maker는 Windows/Android에서 .ogg, iOS/Safari에서 .m4a를 사용하므로 짝이 없으면 다른 플랫폼에서 소리가 나지 않을 수 있습니다.
No .{0} counterpart. RPG Maker uses .ogg on Windows/Android and .m4a on iOS/Safari; without it audio may be silent on other platforms. | 対応する .{0} がありません。RPG Maker は Windows/Android では .ogg、iOS/Safari では .m4a を使うため、ペアがないと他のプラットフォームで音が出ないことがあります。 | 缺少对应的 .{0} 文件。RPG Maker 在 Windows/Android 上使用 .ogg，在 iOS/Safari 上使用 .m4a；缺少配对文件时，其他平台可能没有声音。 | 짝이 되는 .{0} 파일이 없습니다. RPG Maker는 Windows/Android에서 .ogg, iOS/Safari에서 .m4a를 사용하므로 짝이 없으면 다른 플랫폼에서 소리가 나지 않을 수 있습니다.
WAV sangat besar untuk HTML5; pertimbangkan .ogg atau .m4a. | WAV は HTML5 には非常に大きいため、.ogg または .m4a をご検討ください。 | WAV 对 HTML5 来说体积很大；建议改用 .ogg 或 .m4a。 | WAV는 HTML5에 쓰기엔 매우 큽니다. .ogg 또는 .m4a를 고려하세요.
WAV is very large for HTML5; consider .ogg or .m4a. | WAV は HTML5 には非常に大きいため、.ogg または .m4a をご検討ください。 | WAV 对 HTML5 来说体积很大；建议改用 .ogg 或 .m4a。 | WAV는 HTML5에 쓰기엔 매우 큽니다. .ogg 또는 .m4a를 고려하세요.
{0} memuat gambar sebagai .png (nama dilengkapi .png oleh engine); .{1} tidak akan terbaca. | {0} は画像を .png として読み込みます（エンジンが名前に .png を付加します）。.{1} は読み込まれません。 | {0} 以 .png 方式加载图像（引擎会自动补上 .png）；.{1} 将无法读取。 | {0}은(는) 이미지를 .png로 불러옵니다(엔진이 이름에 .png를 붙임). .{1}은(는) 읽히지 않습니다.
{0} loads images as .png (the engine appends .png); .{1} will not be found. | {0} は画像を .png として読み込みます（エンジンが名前に .png を付加します）。.{1} は読み込まれません。 | {0} 以 .png 方式加载图像（引擎会自动补上 .png）；.{1} 将无法读取。 | {0}은(는) 이미지를 .png로 불러옵니다(엔진이 이름에 .png를 붙임). .{1}은(는) 읽히지 않습니다.
.{0} tidak termasuk format gambar {1} (PNG, JPG, WEBP, AVIF). | .{0} は {1} の画像形式（PNG、JPG、WEBP、AVIF）に含まれません。 | .{0} 不属于 {1} 的图像格式（PNG、JPG、WEBP、AVIF）。 | .{0}은(는) {1}의 이미지 형식(PNG, JPG, WEBP, AVIF)이 아닙니다.
.{0} is not an {1} image format (PNG, JPG, WEBP, AVIF). | .{0} は {1} の画像形式（PNG、JPG、WEBP、AVIF）に含まれません。 | .{0} 不属于 {1} 的图像格式（PNG、JPG、WEBP、AVIF）。 | .{0}은(는) {1}의 이미지 형식(PNG, JPG, WEBP, AVIF)이 아닙니다.
.{0} tidak dibaca KAG standar; yang aman PNG, JPG, BMP, TLG. | .{0} は標準の KAG では読み込まれません。安全なのは PNG、JPG、BMP、TLG です。 | 标准 KAG 不会读取 .{0}；稳妥的选择是 PNG、JPG、BMP、TLG。 | .{0}은(는) 표준 KAG에서 읽지 않습니다. 안전한 형식은 PNG, JPG, BMP, TLG입니다.
.{0} is not read by standard KAG; PNG, JPG, BMP, TLG are safe. | .{0} は標準の KAG では読み込まれません。安全なのは PNG、JPG、BMP、TLG です。 | 标准 KAG 不会读取 .{0}；稳妥的选择是 PNG、JPG、BMP、TLG。 | .{0}은(는) 표준 KAG에서 읽지 않습니다. 안전한 형식은 PNG, JPG, BMP, TLG입니다.
.{0} kurang lazim di {1}; yang aman PNG, JPG, WEBP. | .{0} は {1} ではあまり一般的ではありません。安全なのは PNG、JPG、WEBP です。 | .{0} 在 {1} 中不太常见；稳妥的选择是 PNG、JPG、WEBP。 | .{0}은(는) {1}에서 흔하지 않습니다. 안전한 형식은 PNG, JPG, WEBP입니다.
.{0} is uncommon in {1}; PNG, JPG, WEBP are safe. | .{0} は {1} ではあまり一般的ではありません。安全なのは PNG、JPG、WEBP です。 | .{0} 在 {1} 中不太常见；稳妥的选择是 PNG、JPG、WEBP。 | .{0}은(는) {1}에서 흔하지 않습니다. 안전한 형식은 PNG, JPG, WEBP입니다.
Ukuran {0}×{1} melebihi 4096 px; GPU banyak HP gagal memuat tekstur sebesar ini. | サイズ {0}×{1} が 4096 px を超えています。多くのスマートフォンの GPU はこの大きさのテクスチャを読み込めません。 | 尺寸 {0}×{1} 超过 4096 px；许多手机的 GPU 无法加载这么大的纹理。 | 크기 {0}×{1}이(가) 4096 px를 초과합니다. 많은 휴대폰 GPU가 이런 크기의 텍스처를 불러오지 못합니다.
Size {0}×{1} exceeds 4096 px; many phone GPUs fail to load textures this large. | サイズ {0}×{1} が 4096 px を超えています。多くのスマートフォンの GPU はこの大きさのテクスチャを読み込めません。 | 尺寸 {0}×{1} 超过 4096 px；许多手机的 GPU 无法加载这么大的纹理。 | 크기 {0}×{1}이(가) 4096 px를 초과합니다. 많은 휴대폰 GPU가 이런 크기의 텍스처를 불러오지 못합니다.
.{0} kurang lazim di {1}; yang aman .webm (VP8/VP9) dan .mp4 (H.264). | .{0} は {1} ではあまり一般的ではありません。安全なのは .webm（VP8/VP9）と .mp4（H.264）です。 | .{0} 在 {1} 中不太常见；稳妥的选择是 .webm（VP8/VP9）和 .mp4（H.264）。 | .{0}은(는) {1}에서 흔하지 않습니다. 안전한 형식은 .webm(VP8/VP9)과 .mp4(H.264)입니다.
.{0} is uncommon in {1}; .webm (VP8/VP9) and .mp4 (H.264) are safe. | .{0} は {1} ではあまり一般的ではありません。安全なのは .webm（VP8/VP9）と .mp4（H.264）です。 | .{0} 在 {1} 中不太常见；稳妥的选择是 .webm（VP8/VP9）和 .mp4（H.264）。 | .{0}은(는) {1}에서 흔하지 않습니다. 안전한 형식은 .webm(VP8/VP9)과 .mp4(H.264)입니다.
.{0} belum tentu diputar {1}; yang aman .webm, .ogv, .mp4. | .{0} は {1} で再生できるとは限りません。安全なのは .webm、.ogv、.mp4 です。 | {1} 不一定能播放 .{0}；稳妥的选择是 .webm、.ogv、.mp4。 | .{0}은(는) {1}에서 재생된다는 보장이 없습니다. 안전한 형식은 .webm, .ogv, .mp4입니다.
.{0} may not play in {1}; .webm, .ogv, .mp4 are safe. | .{0} は {1} で再生できるとは限りません。安全なのは .webm、.ogv、.mp4 です。 | {1} 不一定能播放 .{0}；稳妥的选择是 .webm、.ogv、.mp4。 | .{0}은(는) {1}에서 재생된다는 보장이 없습니다. 안전한 형식은 .webm, .ogv, .mp4입니다.
.{0} hanya jalan dengan plugin video tertentu; yang lazim .mpg/.wmv/.mp4. | .{0} は特定の動画プラグインでのみ動作します。一般的なのは .mpg/.wmv/.mp4 です。 | .{0} 仅在使用特定视频插件时才能使用；常见格式为 .mpg/.wmv/.mp4。 | .{0}은(는) 특정 동영상 플러그인에서만 동작합니다. 일반적인 형식은 .mpg/.wmv/.mp4입니다.
.{0} needs a specific video plugin; .mpg/.wmv/.mp4 are common. | .{0} は特定の動画プラグインでのみ動作します。一般的なのは .mpg/.wmv/.mp4 です。 | .{0} 仅在使用特定视频插件时才能使用；常见格式为 .mpg/.wmv/.mp4。 | .{0}은(는) 특정 동영상 플러그인에서만 동작합니다. 일반적인 형식은 .mpg/.wmv/.mp4입니다.
.{0} kurang lazim di {1}; yang aman .mp4 dan .webm. | .{0} は {1} ではあまり一般的ではありません。安全なのは .mp4 と .webm です。 | .{0} 在 {1} 中不太常见；稳妥的选择是 .mp4 和 .webm。 | .{0}은(는) {1}에서 흔하지 않습니다. 안전한 형식은 .mp4와 .webm입니다.
.{0} is uncommon in {1}; .mp4 and .webm are safe. | .{0} は {1} ではあまり一般的ではありません。安全なのは .mp4 と .webm です。 | .{0} 在 {1} 中不太常见；稳妥的选择是 .mp4 和 .webm。 | .{0}은(는) {1}에서 흔하지 않습니다. 안전한 형식은 .mp4와 .webm입니다.
Ukuran {0}×{1} bukan kelipatan {2}×{3} (aturan {4}); bagian gambar bisa terpotong atau bergeser. | サイズ {0}×{1} は {2}×{3} の倍数ではありません（{4} の規則）。画像の一部が切れたりずれたりすることがあります。 | 尺寸 {0}×{1} 不是 {2}×{3} 的倍数（{4} 的规则）；图像部分区域可能被裁切或错位。 | 크기 {0}×{1}이(가) {2}×{3}의 배수가 아닙니다({4} 규칙). 이미지 일부가 잘리거나 어긋날 수 있습니다.
Size {0}×{1} is not a multiple of {2}×{3} (rule for {4}); parts of the image may be cut off or shifted. | サイズ {0}×{1} は {2}×{3} の倍数ではありません（{4} の規則）。画像の一部が切れたりずれたりすることがあります。 | 尺寸 {0}×{1} 不是 {2}×{3} 的倍数（{4} 的规则）；图像部分区域可能被裁切或错位。 | 크기 {0}×{1}이(가) {2}×{3}의 배수가 아닙니다({4} 규칙). 이미지 일부가 잘리거나 어긋날 수 있습니다.
karakter tunggal | 単体キャラクター | 单个角色 | 단일 캐릭터
single character | 単体キャラクター | 单个角色 | 단일 캐릭터
lembar karakter | キャラクターシート | 角色图集 | 캐릭터 시트
character sheet | キャラクターシート | 角色图集 | 캐릭터 시트
Bukan UTF-8; {0} membaca teks sebagai UTF-8 sehingga huruf jadi rusak. | UTF-8 ではありません。{0} はテキストを UTF-8 として読むため、文字化けします。 | 不是 UTF-8；{0} 将文本按 UTF-8 读取，因此文字会出现乱码。 | UTF-8이 아닙니다. {0}은(는) 텍스트를 UTF-8로 읽기 때문에 글자가 깨집니다.
Not UTF-8; {0} reads text as UTF-8 so characters will be garbled. | UTF-8 ではありません。{0} はテキストを UTF-8 として読むため、文字化けします。 | 不是 UTF-8；{0} 将文本按 UTF-8 读取，因此文字会出现乱码。 | UTF-8이 아닙니다. {0}은(는) 텍스트를 UTF-8로 읽기 때문에 글자가 깨집니다.
UTF-16; {0} mengharapkan UTF-8. | UTF-16 です。{0} は UTF-8 を想定しています。 | UTF-16；{0} 需要 UTF-8。 | UTF-16입니다. {0}은(는) UTF-8을 기대합니다.
UTF-16; {0} expects UTF-8. | UTF-16 です。{0} は UTF-8 を想定しています。 | UTF-16；{0} 需要 UTF-8。 | UTF-16입니다. {0}은(는) UTF-8을 기대합니다.
UTF-8 dengan BOM; JSON.parse di engine web bisa gagal membaca file ini. | BOM 付き UTF-8 です。Web エンジンの JSON.parse でこのファイルを読み込めない場合があります。 | 带 BOM 的 UTF-8；Web 引擎中的 JSON.parse 可能无法读取此文件。 | BOM이 있는 UTF-8입니다. 웹 엔진의 JSON.parse가 이 파일을 읽지 못할 수 있습니다.
UTF-8 with BOM; JSON.parse in the web engine may fail to read this file. | BOM 付き UTF-8 です。Web エンジンの JSON.parse でこのファイルを読み込めない場合があります。 | 带 BOM 的 UTF-8；Web 引擎中的 JSON.parse 可能无法读取此文件。 | BOM이 있는 UTF-8입니다. 웹 엔진의 JSON.parse가 이 파일을 읽지 못할 수 있습니다.
UTF-8 dengan BOM; BOM bisa merusak tag pertama di skrip. | BOM 付き UTF-8 です。BOM がスクリプトの最初のタグを壊す場合があります。 | 带 BOM 的 UTF-8；BOM 可能破坏脚本中的第一个标签。 | BOM이 있는 UTF-8입니다. BOM이 스크립트의 첫 번째 태그를 망가뜨릴 수 있습니다.
UTF-8 with BOM; the BOM can break the first tag of the script. | BOM 付き UTF-8 です。BOM がスクリプトの最初のタグを壊す場合があります。 | 带 BOM 的 UTF-8；BOM 可能破坏脚本中的第一个标签。 | BOM이 있는 UTF-8입니다. BOM이 스크립트의 첫 번째 태그를 망가뜨릴 수 있습니다.
UTF-8 tanpa BOM; Kirikiri membaca teks tanpa BOM sebagai ANSI (Shift-JIS), sehingga huruf bisa rusak. Beri BOM UTF-8 atau pakai UTF-16. | BOM なし UTF-8 です。Kirikiri は BOM のないテキストを ANSI（Shift-JIS）として読むため、文字化けすることがあります。UTF-8 の BOM を付けるか UTF-16 を使ってください。 | 不带 BOM 的 UTF-8；Kirikiri 会把无 BOM 的文本按 ANSI（Shift-JIS）读取，文字可能出现乱码。请添加 UTF-8 BOM 或改用 UTF-16。 | BOM이 없는 UTF-8입니다. Kirikiri는 BOM 없는 텍스트를 ANSI(Shift-JIS)로 읽어 글자가 깨질 수 있습니다. UTF-8 BOM을 추가하거나 UTF-16을 사용하세요.
UTF-8 without BOM; Kirikiri reads text without BOM as ANSI (Shift-JIS) so characters can be garbled. Add a UTF-8 BOM or use UTF-16. | BOM なし UTF-8 です。Kirikiri は BOM のないテキストを ANSI（Shift-JIS）として読むため、文字化けすることがあります。UTF-8 の BOM を付けるか UTF-16 を使ってください。 | 不带 BOM 的 UTF-8；Kirikiri 会把无 BOM 的文本按 ANSI（Shift-JIS）读取，文字可能出现乱码。请添加 UTF-8 BOM 或改用 UTF-16。 | BOM이 없는 UTF-8입니다. Kirikiri는 BOM 없는 텍스트를 ANSI(Shift-JIS)로 읽어 글자가 깨질 수 있습니다. UTF-8 BOM을 추가하거나 UTF-16을 사용하세요.
FuruArc/0.92 (Android; pencarian cover) | FuruArc/0.92 (Android; カバー検索) | FuruArc/0.92 (Android; 封面搜索) | FuruArc/0.92 (Android; 커버 검색)
Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36
vndb_img=1; vndb_samesite=1 | vndb_img=1; vndb_samesite=1 | vndb_img=1; vndb_samesite=1 | vndb_img=1; vndb_samesite=1
application/json; charset=utf-8 | application/json; charset=utf-8 | application/json; charset=utf-8 | application/json; charset=utf-8
terlalu besar | 大きすぎます | 过大 | 너무 큽니다
Urutan Nemesis tidak valid | Nemesis のシーケンスが無効です | Nemesis 序列无效 | Nemesis 시퀀스가 올바르지 않습니다
Cotopha Image file | Cotopha 画像ファイル | Cotopha 图像文件 | Cotopha 이미지 파일
Bukan file CSX EntisGLS | EntisGLS の CSX ファイルではありません | 不是 EntisGLS CSX 文件 | EntisGLS CSX 파일이 아닙니다
Rekaman CSX rusak | CSX レコードが破損しています | CSX 记录已损坏 | CSX 레코드가 손상되었습니다
Jumlah string CSX tidak valid | CSX の文字列数が無効です | CSX 字符串数量无效 | CSX 문자열 수가 올바르지 않습니다
conststr rusak | conststr が破損しています | conststr 已损坏 | conststr가 손상되었습니다
CSX tanpa seksi conststr (kemungkinan CSX 1.x: belum didukung) | CSX に conststr セクションがありません（CSX 1.x の可能性があり、未対応です） | CSX 没有 conststr 段（可能是 CSX 1.x：尚不支持） | CSX에 conststr 섹션이 없습니다(CSX 1.x일 수 있으며 아직 지원되지 않습니다)
Tidak ada teks non-ASCII di conststr | conststr に非 ASCII テキストがありません | conststr 中没有非 ASCII 文本 | conststr에 비 ASCII 텍스트가 없습니다
Bukan skrip Escu:de (ESCR1_00) | Escu:de スクリプト（ESCR1_00）ではありません | 不是 Escu:de 脚本（ESCR1_00） | Escu:de 스크립트(ESCR1_00)가 아닙니다
Jumlah string tidak valid | 文字列数が無効です | 字符串数量无效 | 문자열 수가 올바르지 않습니다
Ukuran VM tidak valid | VM サイズが無効です | VM 大小无效 | VM 크기가 올바르지 않습니다
String terpotong | 文字列が途中で切れています | 字符串被截断 | 문자열이 잘려 있습니다
# FuruArc checksum (SHA-256)\n | # FuruArc チェックサム（SHA-256）\n | # FuruArc 校验和（SHA-256）\n | # FuruArc 체크섬(SHA-256)\n
yyyy-MM-dd HH:mm | yyyy-MM-dd HH:mm | yyyy-MM-dd HH:mm | yyyy-MM-dd HH:mm
STATUS: ADA MASALAH ({0} masalah, {1} peringatan) | ステータス: 問題あり（問題 {0} 件、警告 {1} 件） | 状态：存在问题（{0} 个问题，{1} 个警告） | 상태: 문제 있음(문제 {0}개, 경고 {1}개)
STATUS: PROBLEMS FOUND ({0} problems, {1} warnings) | ステータス: 問題あり（問題 {0} 件、警告 {1} 件） | 状态：存在问题（{0} 个问题，{1} 个警告） | 상태: 문제 있음(문제 {0}개, 경고 {1}개)
STATUS: ADA PERINGATAN ({0} peringatan) | ステータス: 警告あり（警告 {0} 件） | 状态：有警告（{0} 个警告） | 상태: 경고 있음(경고 {0}개)
STATUS: WARNINGS ({0} warnings) | ステータス: 警告あり（警告 {0} 件） | 状态：有警告（{0} 个警告） | 상태: 경고 있음(경고 {0}개)
STATUS: SEHAT | ステータス: 正常 | 状态：正常 | 상태: 정상
STATUS: HEALTHY | ステータス: 正常 | 状态：正常 | 상태: 정상
Laporan Pemeriksaan File | ファイル検査レポート | 文件检查报告 | 파일 검사 보고서
File Inspection Report | ファイル検査レポート | 文件检查报告 | 파일 검사 보고서
Hasil pemeriksaan | 検査結果 | 检查结果 | 검사 결과
Pemeriksaan integritas | 整合性チェック | 完整性检查 | 무결성 검사
Integrity check | 整合性チェック | 完整性检查 | 무결성 검사
Laporan Pemindaian Terjemahan | 翻訳スキャンレポート | 翻译扫描报告 | 번역 스캔 보고서
Translation Scan Report | 翻訳スキャンレポート | 翻译扫描报告 | 번역 스캔 보고서
… dan {0} lainnya\n | …ほか {0} 件\n | …以及其他 {0} 项\n | … 외 {0}개\n
… and {0} more\n | …ほか {0} 件\n | …以及其他 {0} 项\n | … 외 {0}개\n
Kode kontrol berbeda | 制御コードが異なります | 控制码不同 | 제어 코드가 다릅니다
Baris terlalu panjang | 行が長すぎます | 行过长 | 줄이 너무 깁니다
Tidak konsisten | 一貫性がありません | 不一致 | 일관성이 없습니다
Sama dengan teks asli | 原文と同じです | 与原文相同 | 원문과 같습니다
RPG Maker XP/VX/VX Ace | RPG Maker XP/VX/VX Ace | RPG Maker XP/VX/VX Ace | RPG Maker XP/VX/VX Ace
Kirikiri / KAG | Kirikiri / KAG | Kirikiri / KAG | Kirikiri / KAG
NScripter / ONScripter | NScripter / ONScripter | NScripter / ONScripter | NScripter / ONScripter
Siglus Engine | Siglus Engine | Siglus Engine | Siglus Engine
Softpal ADV System | Softpal ADV System | Softpal ADV System | Softpal ADV System
WillPlus / AdvHD | WillPlus / AdvHD | WillPlus / AdvHD | WillPlus / AdvHD
Wolf RPG | Wolf RPG | Wolf RPG | Wolf RPG
(tanpa ekstensi) | （拡張子なし） | （无扩展名） | (확장자 없음)
Izin folder hilang | フォルダの権限が失われました | 文件夹权限丢失 | 폴더 권한이 사라졌습니다
Folder tidak dapat dibuka | フォルダを開けません | 无法打开文件夹 | 폴더를 열 수 없습니다
Bukan skrip HCB | HCB スクリプトではありません | 不是 HCB 脚本 | HCB 스크립트가 아닙니다
Opcode HCB tidak dikenal: 0x%02x di 0x%x | 不明な HCB オペコード: 0x%02x（0x%x） | 未知的 HCB 操作码：0x%02x（位于 0x%x） | 알 수 없는 HCB 옵코드: 0x%02x (0x%x)
String HCB rusak di 0x%x | 0x%x の HCB 文字列が破損しています | 0x%x 处的 HCB 字符串已损坏 | 0x%x의 HCB 문자열이 손상되었습니다
Instruksi HCB melewati batas | HCB 命令が範囲を超えています | HCB 指令越界 | HCB 명령이 범위를 벗어났습니다
Alamat lompat 0x%x tidak menuju awal instruksi | ジャンプ先 0x%x が命令の先頭ではありません | 跳转地址 0x%x 未指向指令起始位置 | 점프 주소 0x%x이(가) 명령의 시작이 아닙니다
Ukuran file | ファイルサイズ | 文件大小 | 파일 크기
File size | ファイルサイズ | 文件大小 | 파일 크기
Jumlah file | ファイル数 | 文件数量 | 파일 수
File count | ファイル数 | 文件数量 | 파일 수
Jumlah folder | フォルダ数 | 文件夹数量 | 폴더 수
Folder count | フォルダ数 | 文件夹数量 | 폴더 수
Total ukuran asli | 元サイズの合計 | 原始大小合计 | 원본 크기 합계
Total original size | 元サイズの合計 | 原始大小合计 | 원본 크기 합계
Total terkompresi | 圧縮後の合計 | 压缩后合计 | 압축 후 합계
Total packed | 圧縮後の合計 | 压缩后合计 | 압축 후 합계
File terbesar | 最大のファイル | 最大的文件 | 가장 큰 파일
Largest file | 最大のファイル | 最大的文件 | 가장 큰 파일
Jenis file teratas | 上位のファイル種類 | 最常见的文件类型 | 상위 파일 종류
Top file types | 多いファイル形式 | 常见文件类型 | 많은 파일 형식
Kunci XOR | XOR鍵 | XOR 密钥 | XOR 키
tidak ada | なし | 无 | 없음
Path terpanjang | 最長パス | 最长路径 | 가장 긴 경로
Longest path | 最長パス | 最长路径 | 가장 긴 경로
Isi arsip sesuai format {0}: indeks berhasil dibaca. | アーカイブは {0} 形式に一致しています。インデックスを正常に読み込みました。 | 压缩包符合 {0} 格式：索引读取成功。 | 아카이브가 {0} 형식과 일치합니다. 인덱스를 정상적으로 읽었습니다.
Archive matches the {0} format: the index was read successfully. | アーカイブは {0} 形式に一致しています。インデックスを正常に読み込みました。 | 压缩包符合 {0} 格式：索引读取成功。 | 아카이브가 {0} 형식과 일치합니다. 인덱스를 정상적으로 읽었습니다.
Ekstensi .{0} tidak lazim untuk format ini (biasanya {1}), tapi isinya terbaca benar. | 拡張子 .{0} はこの形式では一般的ではありません (通常は {1}) が、内容は正しく読み取れました。 | 扩展名 .{0} 对此格式不常见（通常为 {1}），但内容可正常读取。 | 확장자 .{0}은(는) 이 형식에서 일반적이지 않지만 (보통 {1}) 내용은 정상적으로 읽혔습니다.
Extension .{0} is unusual for this format (usually {1}), but the content reads fine. | 拡張子 .{0} はこの形式では一般的ではありません (通常は {1}) が、内容は正しく読み取れました。 | 扩展名 .{0} 对此格式不常见（通常为 {1}），但内容可正常读取。 | 확장자 .{0}은(는) 이 형식에서 일반적이지 않지만 (보통 {1}) 내용은 정상적으로 읽혔습니다.
Arsip tidak berisi file apa pun. | アーカイブにファイルが含まれていません。 | 压缩包中没有任何文件。 | 아카이브에 파일이 없습니다.
The archive contains no files. | アーカイブにファイルが含まれていません。 | 压缩包中没有任何文件。 | 아카이브에 파일이 없습니다.
Semua posisi file berada di dalam ukuran arsip. | すべてのファイル位置がアーカイブのサイズ内にあります。 | 所有文件位置都在压缩包大小范围内。 | 모든 파일 위치가 아카이브 크기 안에 있습니다.
Every file position lies within the archive size. | すべてのファイル位置がアーカイブのサイズ内にあります。 | 所有文件位置都在压缩包大小范围内。 | 모든 파일 위치가 아카이브 크기 안에 있습니다.
{0} file menunjuk posisi di luar arsip (arsip terpotong/rusak), mis. {1} | {0} 個のファイルがアーカイブ外の位置を指しています (アーカイブの切り詰め/破損)。例: {1} | {0} 个文件指向压缩包之外的位置（压缩包被截断/损坏），例如 {1} | 파일 {0}개가 아카이브 밖의 위치를 가리킵니다 (아카이브가 잘렸거나 손상됨). 예: {1}
{0} files point outside the archive (truncated/corrupt), e.g. {1} | {0} 個のファイルがアーカイブ外の位置を指しています (アーカイブの切り詰め/破損)。例: {1} | {0} 个文件指向压缩包之外的位置（压缩包被截断/损坏），例如 {1} | 파일 {0}개가 아카이브 밖의 위치를 가리킵니다 (아카이브가 잘렸거나 손상됨). 예: {1}
{0} file memiliki ukuran yang melewati akhir arsip. | {0} 個のファイルのサイズがアーカイブの末尾を超えています。 | {0} 个文件的大小超出了压缩包末尾。 | 파일 {0}개의 크기가 아카이브 끝을 넘어갑니다.
{0} files extend past the end of the archive. | {0} 個のファイルのサイズがアーカイブの末尾を超えています。 | {0} 个文件的大小超出了压缩包末尾。 | 파일 {0}개의 크기가 아카이브 끝을 넘어갑니다.
{0} nama file ganda (tidak peka huruf besar/kecil); sebagian bisa saling menimpa saat diekstrak. | {0} 個のファイル名が重複しています (大文字小文字を区別しない)。展開時に上書きされる可能性があります。 | 有 {0} 个重复文件名（不区分大小写），解包时部分文件可能互相覆盖。 | 중복된 파일 이름이 {0}개 있습니다 (대소문자 구분 없음). 풀 때 일부가 서로 덮어쓸 수 있습니다.
{0} duplicate file names (case-insensitive); some may overwrite each other on extract. | {0} 個のファイル名が重複しています (大文字小文字を区別しない)。展開時に上書きされる可能性があります。 | 有 {0} 个重复文件名（不区分大小写），解包时部分文件可能互相覆盖。 | 중복된 파일 이름이 {0}개 있습니다 (대소문자 구분 없음). 풀 때 일부가 서로 덮어쓸 수 있습니다.
{0} nama file memuat karakter kontrol/tidak valid (mungkin salah encoding nama). | {0} 個のファイル名に制御文字/無効な文字が含まれています (ファイル名のエンコードが違う可能性があります)。 | {0} 个文件名包含控制字符/无效字符（文件名编码可能不正确）。 | 파일 이름 {0}개에 제어 문자/잘못된 문자가 있습니다 (파일 이름 인코딩이 다를 수 있음).
{0} file names contain control/invalid characters (possibly a wrong filename encoding). | {0} 個のファイル名に制御文字/無効な文字が含まれています (ファイル名のエンコードが違う可能性があります)。 | {0} 个文件名包含控制字符/无效字符（文件名编码可能不正确）。 | 파일 이름 {0}개에 제어 문자/잘못된 문자가 있습니다 (파일 이름 인코딩이 다를 수 있음).
Ada path sepanjang {0} karakter; sebagian sistem file menolak path > 255. | {0} 文字のパスがあります。255 文字を超えるパスを拒否するファイルシステムがあります。 | 有一个路径长达 {0} 个字符；部分文件系统不接受超过 255 的路径。 | 경로 길이가 {0}자인 항목이 있습니다. 일부 파일 시스템은 255자를 넘는 경로를 허용하지 않습니다.
A path is {0} characters long; some file systems reject paths over 255. | {0} 文字のパスがあります。255 文字を超えるパスを拒否するファイルシステムがあります。 | 有一个路径长达 {0} 个字符；部分文件系统不接受超过 255 的路径。 | 경로 길이가 {0}자인 항목이 있습니다. 일부 파일 시스템은 255자를 넘는 경로를 허용하지 않습니다.
{0} file berukuran 0 byte. | {0} 個のファイルが 0 バイトです。 | {0} 个文件大小为 0 字节。 | 파일 {0}개가 0바이트입니다.
{0} files are 0 bytes. | {0} 個のファイルが 0 バイトです。 | {0} 个文件大小为 0 字节。 | 파일 {0}개가 0바이트입니다.
Format ini menyimpan checksum Adler32 tiap file; dicek penuh lewat Periksa Integritas. | この形式は各ファイルの Adler32 チェックサムを保存しています。完全な確認は整合性チェックで行います。 | 此格式为每个文件保存 Adler32 校验和；可通过完整性检查进行完整校验。 | 이 형식은 파일별 Adler32 체크섬을 저장합니다. 무결성 검사에서 전체를 확인합니다.
This format stores an Adler32 checksum per file; checked in full by Integrity Check. | この形式は各ファイルの Adler32 チェックサムを保存しています。完全な確認は整合性チェックで行います。 | 此格式为每个文件保存 Adler32 校验和；可通过完整性检查进行完整校验。 | 이 형식은 파일별 Adler32 체크섬을 저장합니다. 무결성 검사에서 전체를 확인합니다.
Pemeriksaan di atas hanya membaca indeks. Gunakan Periksa Integritas untuk menguji isi tiap file. | 上記のチェックはインデックスのみを読み取ります。各ファイルの内容を調べるには整合性チェックを使用してください。 | 以上检查仅读取索引。请使用完整性检查来测试每个文件的内容。 | 위 검사는 인덱스만 읽습니다. 각 파일의 내용을 검사하려면 무결성 검사를 사용하세요.
The checks above only read the index. Use Integrity Check to test each file's content. | 上記のチェックはインデックスのみを読み取ります。各ファイルの内容を調べるには整合性チェックを使用してください。 | 以上检查仅读取索引。请使用完整性检查来测试每个文件的内容。 | 위 검사는 인덱스만 읽습니다. 각 파일의 내용을 검사하려면 무결성 검사를 사용하세요.
Jumlah scene | シーン数 | 场景数 | 장면 수
Scene count | シーン数 | 场景数 | 장면 수
Mode enkripsi exe | exe 暗号化モード | exe 加密模式 | exe 암호화 모드
Exe encryption mode | exe 暗号化モード | exe 加密模式 | exe 암호화 모드
ada (butuh kunci) | あり (鍵が必要) | 有（需要密钥） | 있음 (키 필요)
yes (key needed) | あり (鍵が必要) | 有（需要密钥） | 있음 (키 필요)
Scene.pck tidak memakai kunci exe; bisa dibongkar tanpa kunci. | この Scene.pck は exe 鍵を使用していません。鍵なしで展開できます。 | 此 Scene.pck 未使用 exe 密钥，无需密钥即可解包。 | 이 Scene.pck는 exe 키를 사용하지 않습니다. 키 없이 풀 수 있습니다.
This Scene.pck uses no exe key; it can be unpacked without a key. | この Scene.pck は exe 鍵を使用していません。鍵なしで展開できます。 | 此 Scene.pck 未使用 exe 密钥，无需密钥即可解包。 | 이 Scene.pck는 exe 키를 사용하지 않습니다. 키 없이 풀 수 있습니다.
Scene.pck memakai kunci exe; kunci berhasil dipulihkan otomatis ({0}/{1} scene terverifikasi). | この Scene.pck は exe 鍵を使用しており、鍵を自動復元しました ({0}/{1} シーンを検証済み)。 | 此 Scene.pck 使用了 exe 密钥，已自动恢复密钥（已验证 {0}/{1} 个场景）。 | 이 Scene.pck는 exe 키를 사용하며, 키를 자동으로 복원했습니다 (장면 {0}/{1}개 검증됨).
This Scene.pck uses an exe key; it was recovered automatically ({0}/{1} scenes verified). | この Scene.pck は exe 鍵を使用しており、鍵を自動復元しました ({0}/{1} シーンを検証済み)。 | 此 Scene.pck 使用了 exe 密钥，已自动恢复密钥（已验证 {0}/{1} 个场景）。 | 이 Scene.pck는 exe 키를 사용하며, 키를 자동으로 복원했습니다 (장면 {0}/{1}개 검증됨).
Scene.pck memakai kunci exe dan kunci tidak bisa dipulihkan otomatis. Coba Pencari Kunci atau isi opsi Kunci. | この Scene.pck は exe 鍵を使用しており、鍵を自動復元できませんでした。キーファインダーを試すか、鍵オプションを入力してください。 | 此 Scene.pck 使用了 exe 密钥，无法自动恢复。请尝试密钥查找器，或填写密钥选项。 | 이 Scene.pck는 exe 키를 사용하며 키를 자동으로 복원하지 못했습니다. 키 찾기를 사용하거나 키 옵션을 입력하세요.
This Scene.pck uses an exe key that could not be recovered automatically. Try Key Finder or fill the Key option. | この Scene.pck は exe 鍵を使用しており、鍵を自動復元できませんでした。キーファインダーを試すか、鍵オプションを入力してください。 | 此 Scene.pck 使用了 exe 密钥，无法自动恢复。请尝试密钥查找器，或填写密钥选项。 | 이 Scene.pck는 exe 키를 사용하며 키를 자동으로 복원하지 못했습니다. 키 찾기를 사용하거나 키 옵션을 입력하세요.
Scene.pck memuat potongan sumber asli (original source); tidak ikut dikemas ulang oleh FuruArc. | この Scene.pck には元ソース (original source) のチャンクがあり、FuruArc では再パックされません。 | 此 Scene.pck 含有原始源码（original source）数据块，FuruArc 不会重新打包。 | 이 Scene.pck에는 원본 소스(original source) 청크가 있으며 FuruArc는 이를 다시 묶지 않습니다.
This Scene.pck has original-source chunks; FuruArc does not repack them. | この Scene.pck には元ソース (original source) のチャンクがあり、FuruArc では再パックされません。 | 此 Scene.pck 含有原始源码（original source）数据块，FuruArc 不会重新打包。 | 이 Scene.pck에는 원본 소스(original source) 청크가 있으며 FuruArc는 이를 다시 묶지 않습니다.
Kemas Arsip butuh file _FuruArc_Siglus.meta hasil bongkar di folder yang sama. | アーカイブのパックには、展開時に作成された _FuruArc_Siglus.meta ファイルが同じフォルダに必要です。 | 打包压缩包需要同一文件夹中解包时生成的 _FuruArc_Siglus.meta 文件。 | 아카이브 묶기에는 풀기 때 생성된 _FuruArc_Siglus.meta 파일이 같은 폴더에 있어야 합니다.
Pack Archive needs the _FuruArc_Siglus.meta file from unpacking in the same folder. | アーカイブのパックには、展開時に作成された _FuruArc_Siglus.meta ファイルが同じフォルダに必要です。 | 打包压缩包需要同一文件夹中解包时生成的 _FuruArc_Siglus.meta 文件。 | 아카이브 묶기에는 풀기 때 생성된 _FuruArc_Siglus.meta 파일이 같은 폴더에 있어야 합니다.
Gameexe.dat tanpa kunci exe. | exe 鍵なしの Gameexe.dat です。 | 未使用 exe 密钥的 Gameexe.dat。 | exe 키가 없는 Gameexe.dat입니다.
Gameexe.dat without an exe key. | exe 鍵なしの Gameexe.dat です。 | 未使用 exe 密钥的 Gameexe.dat。 | exe 키가 없는 Gameexe.dat입니다.
Gameexe.dat memakai kunci exe; cari kuncinya dengan Pencari Kunci lalu isi opsi Kunci. | Gameexe.dat は exe 鍵を使用しています。キーファインダーで鍵を探し、鍵オプションに入力してください。 | Gameexe.dat 使用了 exe 密钥；请用密钥查找器找到密钥，再填入密钥选项。 | Gameexe.dat는 exe 키를 사용합니다. 키 찾기로 키를 찾은 뒤 키 옵션에 입력하세요.
Gameexe.dat uses an exe key; find it with Key Finder, then fill the Key option. | Gameexe.dat は exe 鍵を使用しています。キーファインダーで鍵を探し、鍵オプションに入力してください。 | Gameexe.dat 使用了 exe 密钥；请用密钥查找器找到密钥，再填入密钥选项。 | Gameexe.dat는 exe 키를 사용합니다. 키 찾기로 키를 찾은 뒤 키 옵션에 입력하세요.
Setiap entri berisi audio Ogg (suara karakter). | すべてのエントリに Ogg 音声 (キャラクターボイス) が含まれています。 | 每个条目都包含 Ogg 音频（角色语音）。 | 모든 항목에 Ogg 오디오(캐릭터 음성)가 들어 있습니다.
Every entry holds Ogg audio (character voice). | すべてのエントリに Ogg 音声 (キャラクターボイス) が含まれています。 | 每个条目都包含 Ogg 音频（角色语音）。 | 모든 항목에 Ogg 오디오(캐릭터 음성)가 들어 있습니다.
Tanda pengenal (magic) sesuai format {0}. | シグネチャ (マジック) が {0} 形式に一致しています。 | 标识（magic）符合 {0} 格式。 | 시그니처(매직)가 {0} 형식과 일치합니다.
The signature (magic) matches the {0} format. | シグネチャ (マジック) が {0} 形式に一致しています。 | 标识（magic）符合 {0} 格式。 | 시그니처(매직)가 {0} 형식과 일치합니다.
Indeks arsip gagal dibaca: {0}. Arsip kemungkinan terpotong/rusak, atau butuh opsi lain (mis. encoding nama file). | アーカイブのインデックスを読み込めませんでした: {0}。アーカイブが切り詰められているか破損している、または別のオプション (例: ファイル名のエンコード) が必要な可能性があります。 | 无法读取压缩包索引：{0}。压缩包可能被截断/损坏，或需要其他选项（例如文件名编码）。 | 아카이브 인덱스를 읽지 못했습니다: {0}. 아카이브가 잘렸거나 손상되었거나 다른 옵션(예: 파일 이름 인코딩)이 필요할 수 있습니다.
The archive index could not be read: {0}. The archive may be truncated/corrupt, or need another option (e.g. filename encoding). | アーカイブのインデックスを読み込めませんでした: {0}。アーカイブが切り詰められているか破損している、または別のオプション (例: ファイル名のエンコード) が必要な可能性があります。 | 无法读取压缩包索引：{0}。压缩包可能被截断/损坏，或需要其他选项（例如文件名编码）。 | 아카이브 인덱스를 읽지 못했습니다: {0}. 아카이브가 잘렸거나 손상되었거나 다른 옵션(예: 파일 이름 인코딩)이 필요할 수 있습니다.
{0} file berhasil dibaca dan didekompresi tanpa galat ({1}). | {0} 個のファイルをエラーなく読み込み・展開しました ({1})。 | 已读取并解压 {0} 个文件，无错误（{1}）。 | 파일 {0}개를 오류 없이 읽고 압축 해제했습니다 ({1}).
{0} files were read and decompressed without errors ({1}). | {0} 個のファイルをエラーなく読み込み・展開しました ({1})。 | 已读取并解压 {0} 个文件，无错误（{1}）。 | 파일 {0}개를 오류 없이 읽고 압축 해제했습니다 ({1}).
{0} dari {1} file gagal dibaca/ukurannya tidak cocok: {2}{3}. Arsip mungkin rusak, atau butuh kunci/opsi yang berbeda. | {1} 個中 {0} 個のファイルで読み込み失敗またはサイズ不一致がありました: {2}{3}。アーカイブが破損しているか、別の鍵/オプションが必要な可能性があります。 | {1} 个文件中有 {0} 个读取失败或大小不匹配：{2}{3}。压缩包可能已损坏，或需要不同的密钥/选项。 | 파일 {1}개 중 {0}개를 읽지 못했거나 크기가 일치하지 않습니다: {2}{3}. 아카이브가 손상되었거나 다른 키/옵션이 필요할 수 있습니다.
{0} of {1} files failed to read / had a size mismatch: {2}{3}. The archive may be corrupt, or need a different key/option. | {1} 個中 {0} 個のファイルで読み込み失敗またはサイズ不一致がありました: {2}{3}。アーカイブが破損しているか、別の鍵/オプションが必要な可能性があります。 | {1} 个文件中有 {0} 个读取失败或大小不匹配：{2}{3}。压缩包可能已损坏，或需要不同的密钥/选项。 | 파일 {1}개 중 {0}개를 읽지 못했거나 크기가 일치하지 않습니다: {2}{3}. 아카이브가 손상되었거나 다른 키/옵션이 필요할 수 있습니다.
Checksum Adler32 cocok untuk {0} file. | {0} 個のファイルで Adler32 チェックサムが一致しました。 | {0} 个文件的 Adler32 校验和匹配。 | 파일 {0}개의 Adler32 체크섬이 일치합니다.
Adler32 checksum matches for {0} files. | {0} 個のファイルで Adler32 チェックサムが一致しました。 | {0} 个文件的 Adler32 校验和匹配。 | 파일 {0}개의 Adler32 체크섬이 일치합니다.
Checksum Adler32 tidak cocok pada {0} file: {1}{2} | {0} 個のファイルで Adler32 チェックサムが一致しません: {1}{2} | {0} 个文件的 Adler32 校验和不匹配：{1}{2} | 파일 {0}개의 Adler32 체크섬이 일치하지 않습니다: {1}{2}
Adler32 mismatch on {0} files: {1}{2} | {0} 個のファイルで Adler32 チェックサムが一致しません: {1}{2} | {0} 个文件的 Adler32 校验和不匹配：{1}{2} | 파일 {0}개의 Adler32 체크섬이 일치하지 않습니다: {1}{2}
Kirikiri / KAG (XP3) | Kirikiri / KAG (XP3) | Kirikiri / KAG (XP3) | Kirikiri / KAG (XP3)
RPG Maker MV / MZ | RPG Maker MV / MZ | RPG Maker MV / MZ | RPG Maker MV / MZ
RPG Maker XP / VX / VX Ace | RPG Maker XP / VX / VX Ace | RPG Maker XP / VX / VX Ace | RPG Maker XP / VX / VX Ace
Nama file | ファイル名 | 文件名 | 파일 이름
File name | ファイル名 | 文件名 | 파일 이름
File besar: hanya {0} pertama yang dianalisis isinya. | 大きいファイル: 先頭の {0} のみ内容を解析しました。 | 大文件：仅分析了前 {0} 的内容。 | 큰 파일: 처음 {0}만 내용을 분석했습니다.
Large file: only the first {0} were analysed. | 大きいファイル: 先頭の {0} のみ内容を解析しました。 | 大文件：仅分析了前 {0} 的内容。 | 큰 파일: 처음 {0}만 내용을 분석했습니다.
The file is empty (0 bytes). | ファイルは空です (0 バイト)。 | 文件为空（0 字节）。 | 파일이 비어 있습니다 (0바이트).
Jenis file | ファイルの種類 | 文件类型 | 파일 유형
File type | ファイルの種類 | 文件类型 | 파일 유형
Aset RPG Maker terenkripsi | 暗号化された RPG Maker アセット | 已加密的 RPG Maker 资源 | 암호화된 RPG Maker 에셋
Encrypted RPG Maker asset | 暗号化された RPG Maker アセット | 已加密的 RPG Maker 资源 | 암호화된 RPG Maker 에셋
File ini TERENKRIPSI (header RPGMV). Dekripsi lewat Alat RPGM > Aset > Dekripsi. | このファイルは暗号化されています (RPGMV ヘッダー)。RPGM ツール > アセット > 復号 で復号してください。 | 此文件已加密（RPGMV 文件头）。请通过 RPGM 工具 > 资源 > 解密 进行解密。 | 이 파일은 암호화되어 있습니다 (RPGMV 헤더). RPGM 도구 > 에셋 > 복호화에서 복호화하세요.
This file is ENCRYPTED (RPGMV header). Decrypt it via RPGM Tools > Assets > Decrypt. | このファイルは暗号化されています (RPGMV ヘッダー)。RPGM ツール > アセット > 復号 で復号してください。 | 此文件已加密（RPGMV 文件头）。请通过 RPGM 工具 > 资源 > 解密 进行解密。 | 이 파일은 암호화되어 있습니다 (RPGMV 헤더). RPGM 도구 > 에셋 > 복호화에서 복호화하세요.
Kunci terdeteksi | 検出された鍵 | 检测到的密钥 | 감지된 키
Detected key | 検出された鍵 | 检测到的密钥 | 감지된 키
Gambar PNG | PNG 画像 | PNG 图像 | PNG 이미지
PNG image | PNG 画像 | PNG 图像 | PNG 이미지
Gambar JPEG | JPEG 画像 | JPEG 图像 | JPEG 이미지
JPEG image | JPEG 画像 | JPEG 图像 | JPEG 이미지
Gambar GIF | GIF 画像 | GIF 图像 | GIF 이미지
GIF image | GIF 画像 | GIF 图像 | GIF 이미지
Gambar BMP | BMP 画像 | BMP 图像 | BMP 이미지
BMP image | BMP 画像 | BMP 图像 | BMP 이미지
Gambar WebP | WebP 画像 | WebP 图像 | WebP 이미지
"""

    const val T10 = """
WebP image | WebP 画像 | WebP 图像 | WebP 이미지
Audio WAV | WAV 音声 | WAV 音频 | WAV 오디오
WAV audio | WAV 音声 | WAV 音频 | WAV 오디오
Audio/video Ogg | Ogg 音声/動画 | Ogg 音频/视频 | Ogg 오디오/비디오
Ogg audio/video | Ogg 音声/動画 | Ogg 音频/视频 | Ogg 오디오/비디오
Audio MP3 | MP3 音声 | MP3 音频 | MP3 오디오
Audio/video MP4/M4A | MP4/M4A 音声/動画 | MP4/M4A 音频/视频 | MP4/M4A 오디오/비디오
Arsip ZIP | ZIP アーカイブ | ZIP 压缩包 | ZIP 아카이브
ZIP archive | ZIP アーカイブ | ZIP 压缩包 | ZIP 아카이브
Ini arsip ZIP. Jika dari game Tyrano, pakai Bongkar Arsip (format Tyrano). | これは ZIP アーカイブです。Tyrano ゲームの場合は、アーカイブの展開 (Tyrano 形式) を使用してください。 | 这是 ZIP 压缩包。如果来自 Tyrano 游戏，请使用解包压缩包（Tyrano 格式）。 | ZIP 아카이브입니다. Tyrano 게임이라면 아카이브 풀기(Tyrano 형식)를 사용하세요.
This is a ZIP archive. For a Tyrano game, use Unpack Archive (Tyrano format). | これは ZIP アーカイブです。Tyrano ゲームの場合は、アーカイブの展開 (Tyrano 形式) を使用してください。 | 这是 ZIP 压缩包。如果来自 Tyrano 游戏，请使用解包压缩包（Tyrano 格式）。 | ZIP 아카이브입니다. Tyrano 게임이라면 아카이브 풀기(Tyrano 형식)를 사용하세요.
Arsip RAR/7z (tidak didukung) | RAR/7z アーカイブ (非対応) | RAR/7z 压缩包（不支持） | RAR/7z 아카이브 (지원 안 함)
RAR/7z archive (unsupported) | RAR/7z アーカイブ (非対応) | RAR/7z 压缩包（不支持） | RAR/7z 아카이브 (지원 안 함)
Format ini tidak didukung FuruArc. Ekstrak dulu dengan aplikasi arsip lain. | この形式は FuruArc では対応していません。先に別のアーカイブツールで展開してください。 | FuruArc 不支持此格式。请先用其他压缩工具解压。 | 이 형식은 FuruArc에서 지원하지 않습니다. 먼저 다른 압축 도구로 풀어 주세요.
FuruArc does not support this format. Extract it with another archive tool first. | この形式は FuruArc では対応していません。先に別のアーカイブツールで展開してください。 | FuruArc 不支持此格式。请先用其他压缩工具解压。 | 이 형식은 FuruArc에서 지원하지 않습니다. 먼저 다른 압축 도구로 풀어 주세요.
Bytecode TJS2 (skrip Kirikiri terkompilasi) | TJS2 バイトコード (コンパイル済み Kirikiri スクリプト) | TJS2 字节码（已编译的 Kirikiri 脚本） | TJS2 바이트코드 (컴파일된 Kirikiri 스크립트)
TJS2 bytecode (compiled Kirikiri script) | TJS2 バイトコード (コンパイル済み Kirikiri スクリプト) | TJS2 字节码（已编译的 Kirikiri 脚本） | TJS2 바이트코드 (컴파일된 Kirikiri 스크립트)
Skrip sudah terkompilasi menjadi bytecode; tidak bisa dibaca/diterjemahkan sebagai teks. | スクリプトはバイトコードにコンパイルされているため、テキストとして読み取り/翻訳できません。 | 脚本已编译为字节码，无法作为文本读取/翻译。 | 스크립트가 바이트코드로 컴파일되어 있어 텍스트로 읽거나 번역할 수 없습니다.
The script is compiled bytecode; it cannot be read/translated as text. | スクリプトはバイトコードにコンパイルされているため、テキストとして読み取り/翻訳できません。 | 脚本已编译为字节码，无法作为文本读取/翻译。 | 스크립트가 바이트코드로 컴파일되어 있어 텍스트로 읽거나 번역할 수 없습니다.
Skrip PSB (.scn Kirikiri/E-mote) | PSB スクリプト (Kirikiri/E-mote の .scn) | PSB 脚本（Kirikiri/E-mote 的 .scn） | PSB 스크립트 (Kirikiri/E-mote .scn)
PSB script (Kirikiri/E-mote .scn) | PSB スクリプト (Kirikiri/E-mote の .scn) | PSB 脚本（Kirikiri/E-mote 的 .scn） | PSB 스크립트 (Kirikiri/E-mote .scn)
Format PSB biner; belum ada alat teks untuknya di FuruArc. | バイナリ形式の PSB です。FuruArc にはまだ対応するテキストツールがありません。 | 二进制 PSB 格式；FuruArc 暂时没有对应的文本工具。 | 바이너리 PSB 형식입니다. FuruArc에는 아직 이를 위한 텍스트 도구가 없습니다.
Binary PSB format; FuruArc has no text tool for it yet. | バイナリ形式の PSB です。FuruArc にはまだ対応するテキストツールがありません。 | 二进制 PSB 格式；FuruArc 暂时没有对应的文本工具。 | 바이너리 PSB 형식입니다. FuruArc에는 아직 이를 위한 텍스트 도구가 없습니다.
Skrip teks Kirikiri (header FE FE) | Kirikiri テキストスクリプト (FE FE ヘッダー) | Kirikiri 文本脚本（FE FE 文件头） | Kirikiri 텍스트 스크립트 (FE FE 헤더)
Kirikiri text script (FE FE header) | Kirikiri テキストスクリプト (FE FE ヘッダー) | Kirikiri 文本脚本（FE FE 文件头） | Kirikiri 텍스트 스크립트 (FE FE 헤더)
Mode 0: UTF-16 polos (tidak dienkripsi). | モード 0: プレーン UTF-16 (暗号化なし)。 | 模式 0：纯 UTF-16（未加密）。 | 모드 0: 일반 UTF-16 (암호화 안 됨).
Mode 0: plain UTF-16 (not encrypted). | モード 0: プレーン UTF-16 (暗号化なし)。 | 模式 0：纯 UTF-16（未加密）。 | 모드 0: 일반 UTF-16 (암호화 안 됨).
Mode 1: TERENKRIPSI (XOR). Butuh dekripsi bawaan Kirikiri/Kirikiroid. | モード 1: 暗号化 (XOR)。Kirikiri/Kirikiroid 標準の復号が必要です。 | 模式 1：已加密（XOR）。需要 Kirikiri/Kirikiroid 内置解密。 | 모드 1: 암호화됨 (XOR). Kirikiri/Kirikiroid 내장 복호화가 필요합니다.
Mode 1: ENCRYPTED (XOR). Needs Kirikiri/Kirikiroid decryption. | モード 1: 暗号化 (XOR)。Kirikiri/Kirikiroid 標準の復号が必要です。 | 模式 1：已加密（XOR）。需要 Kirikiri/Kirikiroid 内置解密。 | 모드 1: 암호화됨 (XOR). Kirikiri/Kirikiroid 내장 복호화가 필요합니다.
Mode 2: TERKOMPRESI/terenkripsi (zlib). Butuh dekode bawaan Kirikiri. | モード 2: 圧縮/暗号化 (zlib)。Kirikiri 標準のデコードが必要です。 | 模式 2：已压缩/加密（zlib）。需要 Kirikiri 内置解码。 | 모드 2: 압축/암호화됨 (zlib). Kirikiri 내장 디코딩이 필요합니다.
Mode 2: COMPRESSED/encrypted (zlib). Needs Kirikiri decoding. | モード 2: 圧縮/暗号化 (zlib)。Kirikiri 標準のデコードが必要です。 | 模式 2：已压缩/加密（zlib）。需要 Kirikiri 内置解码。 | 모드 2: 압축/암호화됨 (zlib). Kirikiri 내장 디코딩이 필요합니다.
Mode {0} tidak dikenal. | モード {0} は不明です。 | 未知模式 {0}。 | 알 수 없는 모드 {0}.
Unknown mode {0}. | モード {0} は不明です。 | 未知模式 {0}。 | 알 수 없는 모드 {0}.
RENPY RPC | RENPY RPC | RENPY RPC | RENPY RPC
File save RPG Maker | RPG Maker セーブファイル | RPG Maker 存档文件 | RPG Maker 세이브 파일
RPG Maker save file | RPG Maker セーブファイル | RPG Maker 存档文件 | RPG Maker 세이브 파일
Isi save tidak bisa didekode (rusak atau bukan save MV/MZ). | セーブの内容をデコードできません (破損しているか、MV/MZ のセーブではありません)。 | 无法解码存档内容（已损坏或不是 MV/MZ 存档）。 | 세이브 내용을 디코딩할 수 없습니다 (손상되었거나 MV/MZ 세이브가 아님).
The save content cannot be decoded (corrupt or not an MV/MZ save). | セーブの内容をデコードできません (破損しているか、MV/MZ のセーブではありません)。 | 无法解码存档内容（已损坏或不是 MV/MZ 存档）。 | 세이브 내용을 디코딩할 수 없습니다 (손상되었거나 MV/MZ 세이브가 아님).
Save berhasil didekode ({0}, resep {1}). | セーブのデコードに成功しました ({0}、レシピ {1})。 | 存档解码成功（{0}，配方 {1}）。 | 세이브를 디코딩했습니다 ({0}, 레시피 {1}).
Save decoded successfully ({0}, recipe {1}). | セーブのデコードに成功しました ({0}、レシピ {1})。 | 存档解码成功（{0}，配方 {1}）。 | 세이브를 디코딩했습니다 ({0}, 레시피 {1}).
JSON di dalam save valid. | セーブ内の JSON は有効です。 | 存档内的 JSON 有效。 | 세이브 안의 JSON이 유효합니다.
The JSON inside the save is valid. | セーブ内の JSON は有効です。 | 存档内的 JSON 有效。 | 세이브 안의 JSON이 유효합니다.
RPG Maker XP | RPG Maker XP | RPG Maker XP | RPG Maker XP
RPG Maker VX | RPG Maker VX | RPG Maker VX | RPG Maker VX
RPG Maker VX Ace | RPG Maker VX Ace | RPG Maker VX Ace | RPG Maker VX Ace
Data Ruby Marshal ({0}) | Ruby Marshal データ ({0}) | Ruby Marshal 数据（{0}） | Ruby Marshal 데이터 ({0})
Ruby Marshal data ({0}) | Ruby Marshal データ ({0}) | Ruby Marshal 数据（{0}） | Ruby Marshal 데이터 ({0})
Header Marshal 4.8 valid. | Marshal 4.8 ヘッダーは有効です。 | Marshal 4.8 文件头有效。 | Marshal 4.8 헤더가 유효합니다.
Valid Marshal 4.8 header. | Marshal 4.8 ヘッダーは有効です。 | Marshal 4.8 文件头有效。 | Marshal 4.8 헤더가 유효합니다.
Ini data biner game, bukan teks; sunting lewat Alat RPGM atau editor RPG Maker. | これはテキストではなくバイナリのゲームデータです。RPGM ツールまたは RPG Maker のエディターで編集してください。 | 这是二进制游戏数据，不是文本；请用 RPGM 工具或 RPG Maker 编辑器进行编辑。 | 텍스트가 아닌 바이너리 게임 데이터입니다. RPGM 도구 또는 RPG Maker 에디터로 편집하세요.
This is binary game data, not text; edit it with RPGM Tools or the RPG Maker editor. | これはテキストではなくバイナリのゲームデータです。RPGM ツールまたは RPG Maker のエディターで編集してください。 | 这是二进制游戏数据，不是文本；请用 RPGM 工具或 RPG Maker 编辑器进行编辑。 | 텍스트가 아닌 바이너리 게임 데이터입니다. RPGM 도구 또는 RPG Maker 에디터로 편집하세요.
File Scripts berisi skrip Ruby yang dikompresi zlib. | Scripts ファイルには zlib 圧縮された Ruby スクリプトが入っています。 | Scripts 文件包含经 zlib 压缩的 Ruby 脚本。 | Scripts 파일에는 zlib으로 압축된 Ruby 스크립트가 들어 있습니다.
The Scripts file holds zlib-compressed Ruby scripts. | Scripts ファイルには zlib 圧縮された Ruby スクリプトが入っています。 | Scripts 文件包含经 zlib 压缩的 Ruby 脚本。 | Scripts 파일에는 zlib으로 압축된 Ruby 스크립트가 들어 있습니다.
Skrip NScripter (nscript.dat) | NScripter スクリプト (nscript.dat) | NScripter 脚本（nscript.dat） | NScripter 스크립트 (nscript.dat)
NScripter script (nscript.dat) | NScripter スクリプト (nscript.dat) | NScripter 脚本（nscript.dat） | NScripter 스크립트 (nscript.dat)
Isinya sudah tampak berupa teks biasa (tidak terenkripsi XOR 0x84). | 内容はすでにプレーンテキストのようです (XOR 0x84 で暗号化されていません)。 | 内容看起来已是纯文本（未经 XOR 0x84 加密）。 | 내용이 이미 일반 텍스트로 보입니다 (XOR 0x84로 암호화되지 않음).
The content already looks like plain text (not XOR 0x84 encrypted). | 内容はすでにプレーンテキストのようです (XOR 0x84 で暗号化されていません)。 | 内容看起来已是纯文本（未经 XOR 0x84 加密）。 | 내용이 이미 일반 텍스트로 보입니다 (XOR 0x84로 암호화되지 않음).
TERENKRIPSI (XOR 0x84). Dekode lewat Alat Skrip NScripter > Dekode nscript.dat. | 暗号化されています (XOR 0x84)。NScripter スクリプトツール > nscript.dat のデコード でデコードしてください。 | 已加密（XOR 0x84）。请通过 NScripter 脚本工具 > 解码 nscript.dat 进行解码。 | 암호화되어 있습니다 (XOR 0x84). NScripter 스크립트 도구 > nscript.dat 디코딩에서 디코딩하세요.
ENCRYPTED (XOR 0x84). Decode it with NScripter Script Tools > Decode nscript.dat. | 暗号化されています (XOR 0x84)。NScripter スクリプトツール > nscript.dat のデコード でデコードしてください。 | 已加密（XOR 0x84）。请通过 NScripter 脚本工具 > 解码 nscript.dat 进行解码。 | 암호화되어 있습니다 (XOR 0x84). NScripter 스크립트 도구 > nscript.dat 디코딩에서 디코딩하세요.
Isi tidak dikenali sebagai nscript.dat (bukan XOR 0x84 sederhana). | 内容が nscript.dat として認識されません (単純な XOR 0x84 ではありません)。 | 内容无法识别为 nscript.dat（不是简单的 XOR 0x84）。 | 내용이 nscript.dat로 인식되지 않습니다 (단순 XOR 0x84가 아님).
The content is not recognised as nscript.dat (not a simple XOR 0x84). | 内容が nscript.dat として認識されません (単純な XOR 0x84 ではありません)。 | 内容无法识别为 nscript.dat（不是简单的 XOR 0x84）。 | 내용이 nscript.dat로 인식되지 않습니다 (단순 XOR 0x84가 아님).
Data biner / tidak dikenal | バイナリ/不明なデータ | 二进制/未知数据 | 바이너리/알 수 없는 데이터
Binary / unknown data | バイナリ/不明なデータ | 二进制/未知数据 | 바이너리/알 수 없는 데이터
Entropi sangat tinggi: isi kemungkinan besar TERENKRIPSI atau terkompresi. | エントロピーが非常に高く、内容は暗号化または圧縮されている可能性が高いです。 | 熵值非常高：内容很可能已加密或压缩。 | 엔트로피가 매우 높습니다. 내용이 암호화되었거나 압축되었을 가능성이 높습니다.
Very high entropy: the content is most likely ENCRYPTED or compressed. | エントロピーが非常に高く、内容は暗号化または圧縮されている可能性が高いです。 | 熵值非常高：内容很可能已加密或压缩。 | 엔트로피가 매우 높습니다. 내용이 암호화되었거나 압축되었을 가능성이 높습니다.
File biner yang tidak dikenali FuruArc sebagai skrip. | FuruArc がスクリプトとして認識できないバイナリファイルです。 | FuruArc 无法识别为脚本的二进制文件。 | FuruArc가 스크립트로 인식하지 못하는 바이너리 파일입니다.
A binary file FuruArc does not recognise as a script. | FuruArc がスクリプトとして認識できないバイナリファイルです。 | FuruArc 无法识别为脚本的二进制文件。 | FuruArc가 스크립트로 인식하지 못하는 바이너리 파일입니다.
Jika ini arsip game, coba Bongkar Arsip; format tak dikenal tidak bisa diperiksa lebih lanjut. | ゲームのアーカイブであれば、アーカイブの展開を試してください。不明な形式はこれ以上調べられません。 | 如果这是游戏压缩包，请尝试解包压缩包；未知格式无法进一步检查。 | 게임 아카이브라면 아카이브 풀기를 시도해 보세요. 알 수 없는 형식은 더 이상 검사할 수 없습니다.
If this is a game archive, try Unpack Archive; unknown formats cannot be inspected further. | ゲームのアーカイブであれば、アーカイブの展開を試してください。不明な形式はこれ以上調べられません。 | 如果这是游戏压缩包，请尝试解包压缩包；未知格式无法进一步检查。 | 게임 아카이브라면 아카이브 풀기를 시도해 보세요. 알 수 없는 형식은 더 이상 검사할 수 없습니다.
JavaScript (plugin/skrip RPG Maker MV/MZ) | JavaScript (RPG Maker MV/MZ のプラグイン/スクリプト) | JavaScript（RPG Maker MV/MZ 插件/脚本） | JavaScript (RPG Maker MV/MZ 플러그인/스크립트)
JavaScript (RPG Maker MV/MZ plugin/script) | JavaScript (RPG Maker MV/MZ のプラグイン/スクリプト) | JavaScript（RPG Maker MV/MZ 插件/脚本） | JavaScript (RPG Maker MV/MZ 플러그인/스크립트)
Kurung kurawal seimbang ({ } = {0}). | 波括弧は対応しています ({ } = {0})。 | 大括号配对平衡（{ } = {0}）。 | 중괄호가 균형을 이룹니다 ({ } = {0}).
Braces balanced ({ } = {0}). | 波括弧は対応しています ({ } = {0})。 | 大括号配对平衡（{ } = {0}）。 | 중괄호가 균형을 이룹니다 ({ } = {0}).
Kurung kurawal tidak seimbang: { = {0}, } = {1} (bisa terpengaruh kurung dalam string/komentar). | 波括弧が対応していません: { = {0}、} = {1} (文字列/コメント内の括弧の影響を受ける場合があります)。 | 大括号不平衡：{ = {0}，} = {1}（可能受字符串/注释中的括号影响）。 | 중괄호가 균형이 맞지 않습니다: { = {0}, } = {1} (문자열/주석 안의 중괄호 영향일 수 있음).
Unbalanced braces: { = {0}, } = {1} (may be skewed by braces in strings/comments). | 波括弧が対応していません: { = {0}、} = {1} (文字列/コメント内の括弧の影響を受ける場合があります)。 | 大括号不平衡：{ = {0}，} = {1}（可能受字符串/注释中的括号影响）。 | 중괄호가 균형이 맞지 않습니다: { = {0}, } = {1} (문자열/주석 안의 중괄호 영향일 수 있음).
Daftar plugin game; urutannya menentukan urutan pemuatan. | ゲームのプラグイン一覧です。順序が読み込み順になります。 | 游戏的插件列表；其顺序即加载顺序。 | 게임의 플러그인 목록입니다. 순서가 로드 순서입니다.
The game's plugin list; its order is the load order. | ゲームのプラグイン一覧です。順序が読み込み順になります。 | 游戏的插件列表；其顺序即加载顺序。 | 게임의 플러그인 목록입니다. 순서가 로드 순서입니다.
Teks biasa | プレーンテキスト | 纯文本 | 일반 텍스트
Plain text | プレーンテキスト | 纯文本 | 일반 텍스트
Tidak dikenali sebagai skrip VN/RPGM tertentu. Untuk skrip bernama khusus, ganti ekstensinya (.rpy, .ks, .s, .txt Artemis). | 特定の VN/RPGM スクリプトとして認識されません。独自名のスクリプトは、正しい拡張子 (.rpy、.ks、.s、Artemis の .txt) に変更してください。 | 无法识别为特定的 VN/RPGM 脚本。对于自定义命名的脚本，请改为正确的扩展名（.rpy、.ks、.s、Artemis 的 .txt）。 | 특정 VN/RPGM 스크립트로 인식되지 않습니다. 이름이 따로 지정된 스크립트는 올바른 확장자(.rpy, .ks, .s, Artemis .txt)로 바꿔 주세요.
Not recognised as a specific VN/RPGM script. For custom-named scripts, give it the right extension (.rpy, .ks, .s, Artemis .txt). | 特定の VN/RPGM スクリプトとして認識されません。独自名のスクリプトは、正しい拡張子 (.rpy、.ks、.s、Artemis の .txt) に変更してください。 | 无法识别为特定的 VN/RPGM 脚本。对于自定义命名的脚本，请改为正确的扩展名（.rpy、.ks、.s、Artemis 的 .txt）。 | 특정 VN/RPGM 스크립트로 인식되지 않습니다. 이름이 따로 지정된 스크립트는 올바른 확장자(.rpy, .ks, .s, Artemis .txt)로 바꿔 주세요.
Ini file aset, bukan skrip. | これはアセットファイルであり、スクリプトではありません。 | 这是资源文件，不是脚本。 | 에셋 파일이며 스크립트가 아닙니다.
This is an asset file, not a script. | これはアセットファイルであり、スクリプトではありません。 | 这是资源文件，不是脚本。 | 에셋 파일이며 스크립트가 아닙니다.
Ekstensi .{0} tidak cocok dengan isinya ({1}). | 拡張子 .{0} が内容 ({1}) と一致しません。 | 扩展名 .{0} 与内容（{1}）不符。 | 확장자 .{0}이(가) 내용({1})과 일치하지 않습니다.
Extension .{0} does not match the content ({1}). | 拡張子 .{0} が内容 ({1}) と一致しません。 | 扩展名 .{0} 与内容（{1}）不符。 | 확장자 .{0}이(가) 내용({1})과 일치하지 않습니다.
Ekstensi sesuai dengan isinya. | 拡張子は内容と一致しています。 | 扩展名与内容相符。 | 확장자가 내용과 일치합니다.
The extension matches the content. | 拡張子は内容と一致しています。 | 扩展名与内容相符。 | 확장자가 내용과 일치합니다.
Jumlah baris | 行数 | 行数 | 줄 수
Line count | 行数 | 行数 | 줄 수
Akhir baris | 改行コード | 换行符 | 줄바꿈
campur (CRLF {0}, LF {1}) | 混在 (CRLF {0}、LF {1}) | 混合（CRLF {0}，LF {1}） | 혼합 (CRLF {0}, LF {1})
mixed (CRLF {0}, LF {1}) | 混在 (CRLF {0}、LF {1}) | 混合（CRLF {0}，LF {1}） | 혼합 (CRLF {0}, LF {1})
{0} karakter tidak valid (�): encoding mungkin bukan {1}. | 無効な文字が {0} 個あります (�)。エンコードが {1} ではない可能性があります。 | 有 {0} 个无效字符（�）：编码可能不是 {1}。 | 잘못된 문자(�)가 {0}개 있습니다. 인코딩이 {1}이(가) 아닐 수 있습니다.
{0} invalid characters (�): the encoding may not be {1}. | 無効な文字が {0} 個あります (�)。エンコードが {1} ではない可能性があります。 | 有 {0} 个无效字符（�）：编码可能不是 {1}。 | 잘못된 문자(�)가 {0}개 있습니다. 인코딩이 {1}이(가) 아닐 수 있습니다.
Ada byte NUL ({0}) di dalam teks; file mungkin biner atau terenkripsi. | テキスト内に NUL バイト ({0}) があります。ファイルはバイナリか暗号化されている可能性があります。 | 文本中有 NUL 字节（{0}）；文件可能是二进制或已加密。 | 텍스트에 NUL 바이트({0})가 있습니다. 파일이 바이너리이거나 암호화되었을 수 있습니다.
There are NUL bytes ({0}) in the text; the file may be binary or encrypted. | テキスト内に NUL バイト ({0}) があります。ファイルはバイナリか暗号化されている可能性があります。 | 文本中有 NUL 字节（{0}）；文件可能是二进制或已加密。 | 텍스트에 NUL 바이트({0})가 있습니다. 파일이 바이너리이거나 암호화되었을 수 있습니다.
UTF-8 tanpa BOM. | BOM なしの UTF-8 です。 | 无 BOM 的 UTF-8。 | BOM 없는 UTF-8입니다.
UTF-8 without BOM. | BOM なしの UTF-8 です。 | 无 BOM 的 UTF-8。 | BOM 없는 UTF-8입니다.
Isi file terbaca sebagai teks (tidak terenkripsi). | ファイルの内容はテキストとして読み取れます (暗号化なし)。 | 文件内容可作为文本读取（未加密）。 | 파일 내용을 텍스트로 읽을 수 있습니다 (암호화되지 않음).
The file reads as text (not encrypted). | ファイルの内容はテキストとして読み取れます (暗号化なし)。 | 文件内容可作为文本读取（未加密）。 | 파일 내용을 텍스트로 읽을 수 있습니다 (암호화되지 않음).
Teks yang bisa diekspor | エクスポート可能なテキスト | 可导出的文本 | 내보낼 수 있는 텍스트
Exportable texts | エクスポート可能なテキスト | 可导出的文本 | 내보낼 수 있는 텍스트
Skrip Ren'Py (.rpy) | Ren'Py スクリプト (.rpy) | Ren'Py 脚本（.rpy） | Ren'Py 스크립트 (.rpy)
Ren'Py script (.rpy) | Ren'Py スクリプト (.rpy) | Ren'Py 脚本（.rpy） | Ren'Py 스크립트 (.rpy)
Jumlah label | ラベル数 | 标签数 | 라벨 수
Label count | ラベル数 | 标签数 | 라벨 수
Struktur indentasi/blok tidak diperiksa penuh; ini pemeriksaan dangkal. | インデント/ブロック構造は完全には確認していません。簡易チェックです。 | 缩进/代码块结构未做完整检查；这只是浅层检查。 | 들여쓰기/블록 구조는 완전히 검사하지 않습니다. 간단한 검사입니다.
Indentation/block structure is not fully checked; this is a shallow check. | インデント/ブロック構造は完全には確認していません。簡易チェックです。 | 缩进/代码块结构未做完整检查；这只是浅层检查。 | 들여쓰기/블록 구조는 완전히 검사하지 않습니다. 간단한 검사입니다.
Tidak ada indentasi tab (Ren'Py menolak tab). | タブによるインデントはありません (Ren'Py はタブを受け付けません)。 | 没有使用制表符缩进（Ren'Py 不接受制表符）。 | 탭 들여쓰기가 없습니다 (Ren'Py는 탭을 허용하지 않음).
No tab indentation (Ren'Py rejects tabs). | タブによるインデントはありません (Ren'Py はタブを受け付けません)。 | 没有使用制表符缩进（Ren'Py 不接受制表符）。 | 탭 들여쓰기가 없습니다 (Ren'Py는 탭을 허용하지 않음).
{0} baris berindentasi TAB (Ren'Py error), mulai baris {1}. | {0} 行が TAB でインデントされています (Ren'Py ではエラー)。{1} 行目から。 | 有 {0} 行使用 TAB 缩进（Ren'Py 会报错），从第 {1} 行开始。 | {0}줄이 TAB으로 들여쓰기되어 있습니다 (Ren'Py 오류). {1}번째 줄부터.
{0} lines are indented with TABs (Ren'Py errors), starting at line {1}. | {0} 行が TAB でインデントされています (Ren'Py ではエラー)。{1} 行目から。 | 有 {0} 行使用 TAB 缩进（Ren'Py 会报错），从第 {1} 行开始。 | {0}줄이 TAB으로 들여쓰기되어 있습니다 (Ren'Py 오류). {1}번째 줄부터.
Tidak ada label ganda. | 重複するラベルはありません。 | 没有重复的标签。 | 중복된 라벨이 없습니다.
No duplicate labels. | 重複するラベルはありません。 | 没有重复的标签。 | 중복된 라벨이 없습니다.
Label ganda: {0} | 重複ラベル: {0} | 重复标签：{0} | 중복 라벨: {0}
Duplicate labels: {0} | 重複ラベル: {0} | 重复标签：{0} | 중복 라벨: {0}
Tanda kutip " berpasangan di semua baris. | 引用符 " はすべての行で対になっています。 | 所有行的双引号 " 都成对出现。 | 모든 줄에서 큰따옴표 "가 짝을 이룹니다.
Double quotes " are paired on every line. | 引用符 " はすべての行で対になっています。 | 所有行的双引号 " 都成对出现。 | 모든 줄에서 큰따옴표 "가 짝을 이룹니다.
{0} baris dengan tanda kutip tidak berpasangan, mulai baris {1}. | {0} 行で引用符が対になっていません ({1} 行目など)。 | 有 {0} 行引号不成对，例如第 {1} 行。 | 따옴표가 짝을 이루지 않는 줄이 {0}개 있습니다 (예: {1}번째 줄).
{0} lines with unpaired quotes, e.g. lines {1}. | {0} 行で引用符が対になっていません ({1} 行目など)。 | 有 {0} 行引号不成对，例如第 {1} 行。 | 따옴표가 짝을 이루지 않는 줄이 {0}개 있습니다 (예: {1}번째 줄).
Tag teks { } tidak seimbang di {0} baris, mis. baris {1}. | テキストタグ { } が {0} 行で対応していません ({1} 行目など)。 | 文本标签 { } 在 {0} 行中不平衡，例如第 {1} 行。 | 텍스트 태그 { }가 {0}줄에서 균형이 맞지 않습니다 (예: {1}번째 줄).
Text tags { } unbalanced on {0} lines, e.g. lines {1}. | テキストタグ { } が {0} 行で対応していません ({1} 行目など)。 | 文本标签 { } 在 {0} 行中不平衡，例如第 {1} 行。 | 텍스트 태그 { }가 {0}줄에서 균형이 맞지 않습니다 (예: {1}번째 줄).
Tag teks { } seimbang di dalam string. | 文字列内のテキストタグ { } は対応しています。 | 字符串内的文本标签 { } 平衡。 | 문자열 안의 텍스트 태그 { }가 균형을 이룹니다.
Text tags { } are balanced inside strings. | 文字列内のテキストタグ { } は対応しています。 | 字符串内的文本标签 { } 均已配对。 | 문자열 안의 텍스트 태그 { }가 짝이 맞습니다.
Skrip TyranoScript (.ks) | TyranoScript スクリプト (.ks) | TyranoScript 脚本 (.ks) | TyranoScript 스크립트 (.ks)
Skrip KAG Kirikiri (.ks) | KAG Kirikiri スクリプト (.ks) | KAG Kirikiri 脚本 (.ks) | KAG Kirikiri 스크립트 (.ks)
Kirikiri KAG script (.ks) | Kirikiri KAG スクリプト (.ks) | Kirikiri KAG 脚本 (.ks) | Kirikiri KAG 스크립트 (.ks)
Semua tag [ ] tertutup di tiap baris. | すべての行で [ ] タグが閉じています。 | 每一行的 [ ] 标签都已闭合。 | 모든 줄에서 [ ] 태그가 닫혀 있습니다.
Every [ ] tag is closed on its line. | すべての行で [ ] タグが閉じています。 | 每一行的 [ ] 标签都已闭合。 | 모든 줄에서 [ ] 태그가 닫혀 있습니다.
{0} baris dengan kurung [ ] tidak seimbang, mis. baris {1} (tag lintas baris juga terdeteksi di sini). | [ ] が対応していない行が {0} 行あります (例: {1} 行目)。複数行にまたがるタグもここで検出されます。 | 有 {0} 行的 [ ] 不配对，例如第 {1} 行（跨行标签也会在此检出）。 | [ ]가 짝이 맞지 않는 줄이 {0}개 있습니다. 예: {1}번째 줄 (여러 줄에 걸친 태그도 여기서 감지됩니다).
{0} lines with unbalanced [ ], e.g. lines {1} (multi-line tags are flagged here too). | [ ] が対応していない行が {0} 行あります (例: {1} 行目)。複数行にまたがるタグもここで検出されます。 | 有 {0} 行的 [ ] 不配对，例如第 {1} 行（跨行标签也会在此检出）。 | [ ]가 짝이 맞지 않는 줄이 {0}개 있습니다. 예: {1}번째 줄 (여러 줄에 걸친 태그도 여기서 감지됩니다).
[{0}] ({1}) dan [{2}] ({3}) tidak seimbang. | [{0}] ({1}) と [{2}] ({3}) が対応していません。 | [{0}] ({1}) 与 [{2}] ({3}) 不配对。 | [{0}] ({1})와 [{2}] ({3})의 짝이 맞지 않습니다.
[{0}] ({1}) and [{2}] ({3}) are unbalanced. | [{0}] ({1}) と [{2}] ({3}) が対応していません。 | [{0}] ({1}) 与 [{2}] ({3}) 不配对。 | [{0}] ({1})와 [{2}] ({3})의 짝이 맞지 않습니다.
Lompatan ke label yang tidak ada di file ini: {0} | このファイルにないラベルへのジャンプ: {0} | 跳转到本文件中不存在的标签：{0} | 이 파일에 없는 라벨로의 점프: {0}
Jumps to labels not in this file: {0} | このファイルにないラベルへのジャンプ: {0} | 跳转到本文件中不存在的标签：{0} | 이 파일에 없는 라벨로의 점프: {0}
Skrip NScripter/ONScripter (0.txt) | NScripter/ONScripter スクリプト (0.txt) | NScripter/ONScripter 脚本 (0.txt) | NScripter/ONScripter 스크립트 (0.txt)
NScripter/ONScripter script (0.txt) | NScripter/ONScripter スクリプト (0.txt) | NScripter/ONScripter 脚本 (0.txt) | NScripter/ONScripter 스크립트 (0.txt)
Blok *define ditemukan. | *define ブロックが見つかりました。 | 找到了 *define 块。 | *define 블록을 찾았습니다.
*define block found. | *define ブロックが見つかりました。 | 找到了 *define 块。 | *define 블록을 찾았습니다.
Blok *define tidak ada (mungkin bukan 0.txt utama). | *define ブロックがありません (メインの 0.txt ではない可能性があります)。 | 没有 *define 块（可能不是主 0.txt）。 | *define 블록이 없습니다 (메인 0.txt가 아닐 수 있습니다).
No *define block (may not be the main 0.txt). | *define ブロックがありません (メインの 0.txt ではない可能性があります)。 | 没有 *define 块（可能不是主 0.txt）。 | *define 블록이 없습니다 (메인 0.txt가 아닐 수 있습니다).
Skrip QLIE (.s teks) | QLIE スクリプト (.s テキスト) | QLIE 脚本 (.s 文本) | QLIE 스크립트 (.s 텍스트)
QLIE script (.s text) | QLIE スクリプト (.s テキスト) | QLIE 脚本 (.s 文本) | QLIE 스크립트 (.s 텍스트)
Tanda kutip pada baris perintah ^ berpasangan. | ^ コマンド行の引用符は対になっています。 | ^ 命令行中的引号成对。 | ^ 명령 줄의 따옴표가 짝을 이룹니다.
Quotes on ^ command lines are paired. | ^ コマンド行の引用符は対になっています。 | ^ 命令行中的引号成对。 | ^ 명령 줄의 따옴표가 짝을 이룹니다.
Tanda kutip tidak berpasangan di baris {0}. | {0} 行目の引用符が対になっていません。 | 第 {0} 行的引号不成对。 | {0}번째 줄의 따옴표가 짝을 이루지 않습니다.
Unpaired quotes on lines {0}. | {0} 行目の引用符が対になっていません。 | 第 {0} 行的引号不成对。 | {0}번째 줄의 따옴표가 짝을 이루지 않습니다.
Tidak ada label (@@) ganda. | 重複する (@@) ラベルはありません。 | 没有重复的 (@@) 标签。 | 중복된 (@@) 라벨이 없습니다.
No duplicate (@@) labels. | 重複する (@@) ラベルはありません。 | 没有重复的 (@@) 标签。 | 중복된 (@@) 라벨이 없습니다.
Label @@ ganda: {0} | 重複する @@ ラベル: {0} | 重复的 @@ 标签：{0} | 중복된 @@ 라벨: {0}
Duplicate @@ labels: {0} | 重複する @@ ラベル: {0} | 重复的 @@ 标签：{0} | 중복된 @@ 라벨: {0}
Skrip Artemis (.ast) | Artemis スクリプト (.ast) | Artemis 脚本 (.ast) | Artemis 스크립트 (.ast)
Artemis script (.ast) | Artemis スクリプト (.ast) | Artemis 脚本 (.ast) | Artemis 스크립트 (.ast)
Struktur tabel .ast terbaca utuh. | .ast のテーブル構造を完全に解析できました。 | .ast 表结构已完整解析。 | .ast 테이블 구조를 완전히 파싱했습니다.
The .ast table structure parsed fully. | .ast のテーブル構造を完全に解析できました。 | .ast 表结构已完整解析。 | .ast 테이블 구조를 완전히 파싱했습니다.
Struktur .ast tidak terbaca: {0} | .ast の構造を解析できません: {0} | 无法解析 .ast 结构：{0} | .ast 구조를 파싱할 수 없습니다: {0}
Could not parse the .ast structure: {0} | .ast の構造を解析できません: {0} | 无法解析 .ast 结构：{0} | .ast 구조를 파싱할 수 없습니다: {0}
Skrip Artemis (.txt) | Artemis スクリプト (.txt) | Artemis 脚本 (.txt) | Artemis 스크립트 (.txt)
Artemis script (.txt) | Artemis スクリプト (.txt) | Artemis 脚本 (.txt) | Artemis 스크립트 (.txt)
Tag [ ] seimbang di setiap baris tag. | すべてのタグ行で [ ] タグが対応しています。 | 每个标签行的 [ ] 标签均已配对。 | 모든 태그 줄에서 [ ] 태그가 짝이 맞습니다.
[ ] tags are balanced on every tag line. | すべてのタグ行で [ ] タグが対応しています。 | 每个标签行的 [ ] 标签均已配对。 | 모든 태그 줄에서 [ ] 태그가 짝이 맞습니다.
Kurung [ ] tidak seimbang di baris {0}. | {0} 行目の [ ] が対応していません。 | 第 {0} 行的 [ ] 不配对。 | {0}번째 줄의 [ ]가 짝이 맞지 않습니다.
Unbalanced [ ] on lines {0}. | {0} 行目の [ ] が対応していません。 | 第 {0} 行的 [ ] 不配对。 | {0}번째 줄의 [ ]가 짝이 맞지 않습니다.
Skrip CatSystem 2 (.cst) | CatSystem 2 スクリプト (.cst) | CatSystem 2 脚本 (.cst) | CatSystem 2 스크립트 (.cst)
CatSystem 2 script (.cst) | CatSystem 2 スクリプト (.cst) | CatSystem 2 脚本 (.cst) | CatSystem 2 스크립트 (.cst)
Jumlah string | 文字列数 | 字符串数量 | 문자열 수
String count | 文字列数 | 字符串数量 | 문자열 수
Header dan tabel string CatScene valid. | CatScene のヘッダーと文字列テーブルは有効です。 | CatScene 头部和字符串表有效。 | CatScene 헤더와 문자열 테이블이 올바릅니다.
CatScene header and string table are valid. | CatScene のヘッダーと文字列テーブルは有効です。 | CatScene 头部和字符串表有效。 | CatScene 헤더와 문자열 테이블이 올바릅니다.
Panjang data cocok dengan header. | データ長がヘッダーと一致しています。 | 数据长度与头部一致。 | 데이터 길이가 헤더와 일치합니다.
Data length matches the header. | データ長がヘッダーと一致しています。 | 数据长度与头部一致。 | 데이터 길이가 헤더와 일치합니다.
Panjang data di header tidak cocok dengan isi. | ヘッダーのデータ長が内容と一致しません。 | 头部中的数据长度与内容不一致。 | 헤더의 데이터 길이가 내용과 일치하지 않습니다.
The data length in the header does not match the content. | ヘッダーのデータ長が内容と一致しません。 | 头部中的数据长度与内容不一致。 | 헤더의 데이터 길이가 내용과 일치하지 않습니다.
Tidak terenkripsi. | 暗号化されていません。 | 未加密。 | 암호화되어 있지 않습니다.
Not encrypted. | 暗号化されていません。 | 未加密。 | 암호화되어 있지 않습니다.
Struktur CatScene tidak valid: {0} | CatScene の構造が無効です: {0} | CatScene 结构无效：{0} | CatScene 구조가 올바르지 않습니다: {0}
Invalid CatScene structure: {0} | CatScene の構造が無効です: {0} | CatScene 结构无效：{0} | CatScene 구조가 올바르지 않습니다: {0}
Scene SiglusEngine (.dat, hasil bongkar Scene.pck) | SiglusEngine シーン (.dat、展開した Scene.pck から) | SiglusEngine 场景 (.dat，来自已解包的 Scene.pck) | SiglusEngine 씬 (.dat, 풀어낸 Scene.pck에서)
SiglusEngine scene (.dat, from an unpacked Scene.pck) | SiglusEngine シーン (.dat、展開した Scene.pck から) | SiglusEngine 场景 (.dat，来自已解包的 Scene.pck) | SiglusEngine 씬 (.dat, 풀어낸 Scene.pck에서)
Kepala scene Siglus valid. | Siglus シーンのヘッダーは有効です。 | Siglus 场景头部有效。 | Siglus 씬 헤더가 올바릅니다.
Siglus scene header is valid. | Siglus シーンのヘッダーは有効です。 | Siglus 场景头部有效。 | Siglus 씬 헤더가 올바릅니다.
File besar; statistik string tidak dihitung. Ekspor Teks tetap bisa dipakai. | ファイルが大きいため、文字列の統計は省略しました。テキストのエクスポートは引き続き使えます。 | 文件较大，已跳过字符串统计。仍可使用导出文本。 | 파일이 커서 문자열 통계를 건너뛰었습니다. 텍스트 내보내기는 계속 사용할 수 있습니다.
Large file; string statistics were skipped. Export Text still works. | ファイルが大きいため、文字列の統計は省略しました。テキストのエクスポートは引き続き使えます。 | 文件较大，已跳过字符串统计。仍可使用导出文本。 | 파일이 커서 문자열 통계를 건너뛰었습니다. 텍스트 내보내기는 계속 사용할 수 있습니다.
Struktur scene Siglus tidak valid (terpotong/rusak). | Siglus シーンの構造が無効です (途切れているか破損しています)。 | Siglus 场景结构无效（被截断或已损坏）。 | Siglus 씬 구조가 올바르지 않습니다 (잘렸거나 손상됨).
Invalid Siglus scene structure (truncated/corrupt). | Siglus シーンの構造が無効です (途切れているか破損しています)。 | Siglus 场景结构无效（被截断或已损坏）。 | Siglus 씬 구조가 올바르지 않습니다 (잘렸거나 손상됨).
Kepala dan tabel string scene valid. | シーンのヘッダーと文字列テーブルは有効です。 | 场景头部和字符串表有效。 | 씬 헤더와 문자열 테이블이 올바릅니다.
Scene header and string table are valid. | シーンのヘッダーと文字列テーブルは有効です。 | 场景头部和字符串表有效。 | 씬 헤더와 문자열 테이블이 올바릅니다.
Teks dipilih dengan menyaring string non-ASCII, bukan analisis bytecode. | テキストはバイトコード解析ではなく、非 ASCII 文字列の絞り込みで抽出しています。 | 文本是通过筛选非 ASCII 字符串提取的，而非字节码分析。 | 텍스트는 바이트코드 분석이 아니라 비 ASCII 문자열을 걸러서 선택합니다.
Texts are picked by filtering non-ASCII strings, not by bytecode analysis. | テキストはバイトコード解析ではなく、非 ASCII 文字列の絞り込みで抽出しています。 | 文本是通过筛选非 ASCII 字符串提取的，而非字节码分析。 | 텍스트는 바이트코드 분석이 아니라 비 ASCII 문자열을 걸러서 선택합니다.
Skrip Ren'Py terkompilasi (.rpyc) | コンパイル済み Ren'Py スクリプト (.rpyc) | 已编译的 Ren'Py 脚本 (.rpyc) | 컴파일된 Ren'Py 스크립트 (.rpyc)
Compiled Ren'Py script (.rpyc) | コンパイル済み Ren'Py スクリプト (.rpyc) | 已编译的 Ren'Py 脚本 (.rpyc) | 컴파일된 Ren'Py 스크립트 (.rpyc)
Versi kontainer | コンテナのバージョン | 容器版本 | 컨테이너 버전
Container version | コンテナのバージョン | 容器版本 | 컨테이너 버전
RENPY RPC2 | RENPY RPC2 | RENPY RPC2 | RENPY RPC2
RPC1 / zlib | RPC1 / zlib | RPC1 / zlib | RPC1 / zlib
Jumlah statement teratas | 最上位のステートメント数 | 顶层语句数 | 최상위 문 수
Top-level statements | 最上位のステートメント数 | 顶层语句数 | 최상위 문 수
Kontainer dan pickle berhasil dibaca. | コンテナと pickle を正常に読み込みました。 | 已成功读取容器和 pickle。 | 컨테이너와 pickle을 정상적으로 읽었습니다.
Container and pickle were read successfully. | コンテナと pickle を正常に読み込みました。 | 已成功读取容器和 pickle。 | 컨테이너와 pickle을 정상적으로 읽었습니다.
Baris hasil dekompilasi | 逆コンパイルされた行数 | 反编译的行数 | 디컴파일된 줄 수
Decompiled lines | 逆コンパイルされた行数 | 反编译的行数 | 디컴파일된 줄 수
Bisa didekompilasi ke .rpy lewat Alat Skrip Ren'Py. | Ren'Py スクリプトツールで .rpy に逆コンパイルできます。 | 可通过 Ren'Py 脚本工具反编译为 .rpy。 | Ren'Py 스크립트 도구로 .rpy로 디컴파일할 수 있습니다.
Can be decompiled to .rpy via the Ren'Py script tool. | Ren'Py スクリプトツールで .rpy に逆コンパイルできます。 | 可通过 Ren'Py 脚本工具反编译为 .rpy。 | Ren'Py 스크립트 도구로 .rpy로 디컴파일할 수 있습니다.
Terbaca, tapi gagal didekompilasi: {0} | 読み込めましたが、逆コンパイルに失敗しました: {0} | 可以读取，但反编译失败：{0} | 읽을 수는 있지만 디컴파일에 실패했습니다: {0}
Readable, but decompilation failed: {0} | 読み込めましたが、逆コンパイルに失敗しました: {0} | 可以读取，但反编译失败：{0} | 읽을 수는 있지만 디컴파일에 실패했습니다: {0}
Bukan rpyc yang valid atau rusak: {0} | 有効な rpyc ではないか、破損しています: {0} | 不是有效的 rpyc 或已损坏：{0} | 올바른 rpyc가 아니거나 손상되었습니다: {0}
Not a valid rpyc or corrupt: {0} | 有効な rpyc ではないか、破損しています: {0} | 不是有效的 rpyc 或已损坏：{0} | 올바른 rpyc가 아니거나 손상되었습니다: {0}
Data JSON | JSON データ | JSON 数据 | JSON 데이터
JSON data | JSON データ | JSON 数据 | JSON 데이터
JSON valid. | 有効な JSON です。 | JSON 有效。 | 올바른 JSON입니다.
Valid JSON. | 有効な JSON です。 | JSON 有效。 | 올바른 JSON입니다.
objek ({0} kunci) | オブジェクト ({0} 個のキー) | 对象（{0} 个键） | 객체 (키 {0}개)
object ({0} keys) | オブジェクト ({0} 個のキー) | 对象（{0} 个键） | 객체 (키 {0}개)
array ({0} elemen) | 配列 ({0} 個の要素) | 数组（{0} 个元素） | 배열 (요소 {0}개)
array ({0} items) | 配列 ({0} 個の要素) | 数组（{0} 个元素） | 배열 (요소 {0}개)
nilai tunggal | 単一の値 | 单个值 | 단일 값
single value | 単一の値 | 单个值 | 단일 값
Data RPG Maker | RPG Maker データ | RPG Maker 数据 | RPG Maker 데이터
Struktur data RPG Maker dikenali dan bisa diekspor lewat Terjemahan Data. | RPG Maker のデータ構造を認識しました。データ翻訳からエクスポートできます。 | 已识别 RPG Maker 数据结构，可通过数据翻译导出。 | RPG Maker 데이터 구조를 인식했습니다. 데이터 번역에서 내보낼 수 있습니다.
"""

    const val T11 = """
RPG Maker data structure recognised; exportable via Data Translation. | RPG Maker のデータ構造を認識しました。データ翻訳からエクスポートできます。 | 已识别 RPG Maker 数据结构，可通过数据翻译导出。 | RPG Maker 데이터 구조를 인식했습니다. 데이터 번역에서 내보낼 수 있습니다.
JSON valid tetapi struktur RPG Maker tidak dikenali: {0} | JSON は有効ですが、RPG Maker の構造を認識できません: {0} | JSON 有效，但无法识别 RPG Maker 结构：{0} | JSON은 올바르지만 RPG Maker 구조를 인식하지 못했습니다: {0}
Valid JSON but the RPG Maker structure is not recognised: {0} | JSON は有効ですが、RPG Maker の構造を認識できません: {0} | JSON 有效，但无法识别 RPG Maker 结构：{0} | JSON은 올바르지만 RPG Maker 구조를 인식하지 못했습니다: {0}
Kunci enkripsi aset | アセットの暗号化キー | 资源加密密钥 | 에셋 암호화 키
Asset encryption key | アセットの暗号化キー | 资源加密密钥 | 에셋 암호화 키
Gambar terenkripsi: {0}, audio terenkripsi: {1}. | 暗号化された画像: {0}、暗号化された音声: {1}。 | 已加密图片：{0}，已加密音频：{1}。 | 암호화된 이미지: {0}, 암호화된 오디오: {1}.
Encrypted images: {0}, encrypted audio: {1}. | 暗号化された画像: {0}、暗号化された音声: {1}。 | 已加密图片：{0}，已加密音频：{1}。 | 암호화된 이미지: {0}, 암호화된 오디오: {1}.
Judul game | ゲームタイトル | 游戏标题 | 게임 제목
Game title | ゲームタイトル | 游戏标题 | 게임 제목
Arsip terpotong di posisi {0} | アーカイブが {0} の位置で途切れています | 压缩包在位置 {0} 处被截断 | 아카이브가 {0} 위치에서 잘렸습니다
Arsip terpotong | アーカイブが途切れています | 压缩包被截断 | 아카이브가 잘렸습니다
Tidak ada teks Itufuru ditemukan | Itufuru のテキストが見つかりません | 未找到 Itufuru 文本 | Itufuru 텍스트를 찾을 수 없습니다
karakter tak terduga | 予期しない文字 | 意外的字符 | 예기치 않은 문자
JSON tidak valid ({0}) di baris {1}, kolom {2} | JSON が無効です ({0}): {1} 行目、{2} 列目 | JSON 无效（{0}）：第 {1} 行，第 {2} 列 | JSON이 올바르지 않습니다 ({0}): {1}번째 줄, {2}번째 열
terlalu dalam | ネストが深すぎます | 嵌套过深 | 중첩이 너무 깊습니다
data berakhir terlalu cepat | データが早く終わりすぎています | 数据过早结束 | 데이터가 너무 일찍 끝났습니다
literal salah | リテラルが不正です | 字面量错误 | 리터럴이 올바르지 않습니다
angka kosong | 数値が空です | 数字为空 | 숫자가 비어 있습니다
string tidak ditutup | 文字列が閉じられていません | 字符串未闭合 | 문자열이 닫히지 않았습니다
escape terpotong | エスケープが途切れています | 转义序列被截断 | 이스케이프가 잘렸습니다
escape \u terpotong | \u エスケープが途切れています | \u 转义序列被截断 | \u 이스케이프가 잘렸습니다
escape \u salah | \u エスケープが不正です | \u 转义序列错误 | \u 이스케이프가 올바르지 않습니다
escape \{0} tidak dikenal | 不明なエスケープ \{0} です | 未知的转义序列 \{0} | 알 수 없는 이스케이프 \{0}입니다
array tidak ditutup | 配列が閉じられていません | 数组未闭合 | 배열이 닫히지 않았습니다
diharapkan , atau ] | , または ] が必要です | 应为 , 或 ] | , 또는 ]가 필요합니다
diharapkan nama kunci | キー名が必要です | 应为键名 | 키 이름이 필요합니다
objek tidak ditutup | オブジェクトが閉じられていません | 对象未闭合 | 객체가 닫히지 않았습니다
diharapkan , atau } | , または } が必要です | 应为 , 或 } | , 또는 }가 필요합니다
Kirikiri XP3 | Kirikiri XP3 | Kirikiri XP3 | Kirikiri XP3
Tidak ada file terenkripsi yang dikenali di folder ini. | このフォルダーに、認識できる暗号化ファイルはありません。 | 此文件夹中没有可识别的加密文件。 | 이 폴더에 인식된 암호화 파일이 없습니다.
No recognised encrypted files in this folder. | このフォルダーに、認識できる暗号化ファイルはありません。 | 此文件夹中没有可识别的加密文件。 | 이 폴더에 인식된 암호화 파일이 없습니다.
{0}: Scene.pck Siglus ini tidak memakai kunci exe. | {0}: この Siglus Scene.pck は exe キーを使用していません。 | {0}：此 Siglus Scene.pck 不使用 exe 密钥。 | {0}: 이 Siglus Scene.pck는 exe 키를 사용하지 않습니다.
{0}: this Siglus Scene.pck uses no exe key. | {0}: この Siglus Scene.pck は exe キーを使用していません。 | {0}：此 Siglus Scene.pck 不使用 exe 密钥。 | {0}: 이 Siglus Scene.pck는 exe 키를 사용하지 않습니다.
{0}: kunci Siglus tidak ditemukan (data scene tidak cocok dengan pola yang dikenal). | {0}: Siglus キーが見つかりません (シーンデータが既知のパターンと一致しません)。 | {0}：未找到 Siglus 密钥（场景数据与已知模式不匹配）。 | {0}: Siglus 키를 찾을 수 없습니다 (씬 데이터가 알려진 패턴과 일치하지 않음).
{0}: Siglus key not found (scene data does not match the known pattern). | {0}: Siglus キーが見つかりません (シーンデータが既知のパターンと一致しません)。 | {0}：未找到 Siglus 密钥（场景数据与已知模式不匹配）。 | {0}: Siglus 키를 찾을 수 없습니다 (씬 데이터가 알려진 패턴과 일치하지 않음).
Dipulihkan dari data Scene.pck: {0} dari {1} scene berhasil didekripsi dengan kunci ini. | Scene.pck のデータから復元しました: {1} 個中 {0} 個のシーンがこのキーで正しく復号できます。 | 已从 Scene.pck 数据中恢复：{1} 个场景中有 {0} 个可用此密钥正确解密。 | Scene.pck 데이터에서 복원했습니다: 씬 {1}개 중 {0}개가 이 키로 올바르게 복호화됩니다.
Recovered from the Scene.pck data: {0} of {1} scenes decrypt correctly with this key. | Scene.pck のデータから復元しました: {1} 個中 {0} 個のシーンがこのキーで正しく復号できます。 | 已从 Scene.pck 数据中恢复：{1} 个场景中有 {0} 个可用此密钥正确解密。 | Scene.pck 데이터에서 복원했습니다: 씬 {1}개 중 {0}개가 이 키로 올바르게 복호화됩니다.
Gameexe.dat juga cocok dengan kunci ini. | Gameexe.dat もこのキーと一致します。 | Gameexe.dat 也与此密钥匹配。 | Gameexe.dat도 이 키와 일치합니다.
Gameexe.dat matches this key too. | Gameexe.dat もこのキーと一致します。 | Gameexe.dat 也与此密钥匹配。 | Gameexe.dat도 이 키와 일치합니다.
Gameexe.dat di folder ini tidak cocok dengan kunci ini. | このフォルダーの Gameexe.dat はこのキーと一致しません。 | 此文件夹中的 Gameexe.dat 与此密钥不匹配。 | 이 폴더의 Gameexe.dat는 이 키와 일치하지 않습니다.
Gameexe.dat here does not match this key. | このフォルダーの Gameexe.dat はこのキーと一致しません。 | 此文件夹中的 Gameexe.dat 与此密钥不匹配。 | 이 폴더의 Gameexe.dat는 이 키와 일치하지 않습니다.
Kunci tidak tersimpan utuh di SiglusEngine.exe (dirakit saat game berjalan), jadi dicari dari data scene. | キーは SiglusEngine.exe に完全な形では保存されていない (実行時に組み立てられる) ため、シーンデータから求めました。 | 密钥并未完整存储在 SiglusEngine.exe 中（运行时才组装），因此从场景数据中推导。 | 키는 SiglusEngine.exe에 온전히 저장되어 있지 않아(실행 시 조립됨) 씬 데이터에서 찾았습니다.
The key is not stored whole in SiglusEngine.exe (it is assembled at run time), so it is derived from the scene data. | キーは SiglusEngine.exe に完全な形では保存されていない (実行時に組み立てられる) ため、シーンデータから求めました。 | 密钥并未完整存储在 SiglusEngine.exe 中（运行时才组装），因此从场景数据中推导。 | 키는 SiglusEngine.exe에 온전히 저장되어 있지 않아(실행 시 조립됨) 씬 데이터에서 찾았습니다.
Kunci exe (16 byte) | exe キー (16 バイト) | exe 密钥 (16 字节) | exe 키 (16바이트)
Exe key (16 bytes) | exe キー (16 バイト) | exe 密钥 (16 字节) | exe 키 (16바이트)
Gameexe.dat Siglus terenkripsi, tetapi tidak ada Scene.pck di folder ini untuk mencari kuncinya. | Siglus の Gameexe.dat は暗号化されていますが、キーを求めるための Scene.pck がこのフォルダーにありません。 | Siglus 的 Gameexe.dat 已加密，但此文件夹中没有可用于推导密钥的 Scene.pck。 | Siglus의 Gameexe.dat가 암호화되어 있지만, 키를 찾을 Scene.pck가 이 폴더에 없습니다.
Siglus Gameexe.dat is encrypted, but there is no Scene.pck here to derive the key from. | Siglus の Gameexe.dat は暗号化されていますが、キーを求めるための Scene.pck がこのフォルダーにありません。 | Siglus 的 Gameexe.dat 已加密，但此文件夹中没有可用于推导密钥的 Scene.pck。 | Siglus의 Gameexe.dat가 암호화되어 있지만, 키를 찾을 Scene.pck가 이 폴더에 없습니다.
Kunci enkripsi aset (16 byte) | アセットの暗号化キー (16 バイト) | 资源加密密钥 (16 字节) | 에셋 암호화 키 (16바이트)
Asset encryption key (16 bytes) | アセットの暗号化キー (16 バイト) | 资源加密密钥 (16 字节) | 에셋 암호화 키 (16바이트)
Tertulis di System.json (encryptionKey) dan cocok dengan header PNG terenkripsi ({0}). | System.json (encryptionKey) に記載があり、暗号化された PNG ヘッダー ({0}) と一致します。 | 记录在 System.json (encryptionKey) 中，且与加密 PNG 头部 ({0}) 匹配。 | System.json (encryptionKey)에 기록되어 있으며 암호화된 PNG 헤더 ({0})와 일치합니다.
Stored in System.json (encryptionKey) and matches the encrypted PNG header ({0}). | System.json (encryptionKey) に記載があり、暗号化された PNG ヘッダー ({0}) と一致します。 | 记录在 System.json (encryptionKey) 中，且与加密 PNG 头部 ({0}) 匹配。 | System.json (encryptionKey)에 기록되어 있으며 암호화된 PNG 헤더 ({0})와 일치합니다.
Diturunkan dari header PNG terenkripsi; ini kunci yang benar-benar dipakai aset. | 暗号化された PNG ヘッダーから求めたキーで、アセットが実際に使用しているキーです。 | 由加密 PNG 头部推导而来，这是资源实际使用的密钥。 | 암호화된 PNG 헤더에서 구한 키로, 에셋이 실제로 사용하는 키입니다.
Derived from an encrypted PNG header; this is the key the assets really use. | 暗号化された PNG ヘッダーから求めたキーで、アセットが実際に使用しているキーです。 | 由加密 PNG 头部推导而来，这是资源实际使用的密钥。 | 암호화된 PNG 헤더에서 구한 키로, 에셋이 실제로 사용하는 키입니다.
System.json ({0}) memuat kunci berbeda ({1}); kunci dari header aset yang dipakai. | System.json ({0}) には異なるキー ({1}) が記載されています。アセットヘッダーから求めたキーを使用します。 | System.json ({0}) 中记录的是另一个密钥 ({1})；将使用由资源头部得到的密钥。 | System.json ({0})에 다른 키 ({1})가 들어 있습니다. 에셋 헤더에서 구한 키를 사용합니다.
System.json ({0}) holds a different key ({1}); the key from the asset header is used. | System.json ({0}) には異なるキー ({1}) が記載されています。アセットヘッダーから求めたキーを使用します。 | System.json ({0}) 中记录的是另一个密钥 ({1})；将使用由资源头部得到的密钥。 | System.json ({0})에 다른 키 ({1})가 들어 있습니다. 에셋 헤더에서 구한 키를 사용합니다.
Tertulis di System.json (encryptionKey); belum bisa dicocokkan dengan header PNG (tidak ada .rpgmvp/.png_). | System.json (encryptionKey) に記載がありますが、PNG ヘッダーとの照合はできませんでした (.rpgmvp/.png_ がありません)。 | 记录在 System.json (encryptionKey) 中；无法与 PNG 头部核对（没有 .rpgmvp/.png_）。 | System.json (encryptionKey)에 기록되어 있지만 PNG 헤더와 대조할 수 없었습니다 (.rpgmvp/.png_ 없음).
Stored in System.json (encryptionKey); could not be checked against a PNG header (no .rpgmvp/.png_). | System.json (encryptionKey) に記載がありますが、PNG ヘッダーとの照合はできませんでした (.rpgmvp/.png_ がありません)。 | 记录在 System.json (encryptionKey) 中；无法与 PNG 头部核对（没有 .rpgmvp/.png_）。 | System.json (encryptionKey)에 기록되어 있지만 PNG 헤더와 대조할 수 없었습니다 (.rpgmvp/.png_ 없음).
System.json tidak memuat kunci; kunci diturunkan dari header PNG terenkripsi. | System.json にキーがないため、暗号化された PNG ヘッダーから求めました。 | System.json 中没有密钥；已由加密 PNG 头部推导。 | System.json에 키가 없어 암호화된 PNG 헤더에서 구했습니다.
System.json has no key; derived from an encrypted PNG header. | System.json にキーがないため、暗号化された PNG ヘッダーから求めました。 | System.json 中没有密钥；已由加密 PNG 头部推导。 | System.json에 키가 없어 암호화된 PNG 헤더에서 구했습니다.
Ada {0} aset RPGM terenkripsi, tetapi kunci tidak bisa ditemukan (tidak ada System.json dengan encryptionKey dan tidak ada gambar PNG terenkripsi). | 暗号化された RPGM アセットが {0} 個ありますが、キーが見つかりません (encryptionKey を含む System.json も、暗号化された PNG 画像もありません)。 | 发现 {0} 个加密的 RPGM 资源，但找不到密钥（没有含 encryptionKey 的 System.json，也没有加密的 PNG 图片）。 | 암호화된 RPGM 에셋이 {0}개 있지만 키를 찾을 수 없습니다 (encryptionKey가 있는 System.json도, 암호화된 PNG 이미지도 없음).
{0} encrypted RPGM assets found, but no key could be found (no System.json with encryptionKey and no encrypted PNG). | 暗号化された RPGM アセットが {0} 個ありますが、キーが見つかりません (encryptionKey を含む System.json も、暗号化された PNG 画像もありません)。 | 发现 {0} 个加密的 RPGM 资源，但找不到密钥（没有含 encryptionKey 的 System.json，也没有加密的 PNG 图片）。 | 암호화된 RPGM 에셋이 {0}개 있지만 키를 찾을 수 없습니다 (encryptionKey가 있는 System.json도, 암호화된 PNG 이미지도 없음).
{0}: {1} tidak memakai kunci XOR. | {0}: {1} は XOR キーを使用していません。 | {0}：{1} 不使用 XOR 密钥。 | {0}: {1}은(는) XOR 키를 사용하지 않습니다.
{0}: {1} uses no XOR key. | {0}: {1} は XOR キーを使用していません。 | {0}：{1} 不使用 XOR 密钥。 | {0}: {1}은(는) XOR 키를 사용하지 않습니다.
Kunci XOR 1 byte | 1 バイト XOR キー | 1 字节 XOR 密钥 | 1바이트 XOR 키
1-byte XOR key | 1 バイト XOR キー | 1 字节 XOR 密钥 | 1바이트 XOR 키
Ditebak dari header isi arsip yang diketahui (kandidat dari suara terbanyak). {0} entri. | アーカイブ内の既知のファイルヘッダーから推測しました (多数決による候補)。{0} 件。 | 根据压缩包内已知文件头推测（多数票候选）。{0} 项。 | 아카이브 안의 알려진 파일 헤더로 추측했습니다 (다수결 후보). {0}개 항목.
Guessed from known file headers inside the archive (majority vote). {0} entries. | アーカイブ内の既知のファイルヘッダーから推測しました (多数決による候補)。{0} 件。 | 根据压缩包内已知文件头推测（多数票候选）。{0} 项。 | 아카이브 안의 알려진 파일 헤더로 추측했습니다 (다수결 후보). {0}개 항목.
(bawaan, tidak ada resource V_CODE2 di exe) | (デフォルト。exe に V_CODE2 リソースがありません) | （默认值，exe 中没有 V_CODE2 资源） | (기본값, exe에 V_CODE2 리소스 없음)
(default, no V_CODE2 resource in exe) | (デフォルト。exe に V_CODE2 リソースがありません) | （默认值，exe 中没有 V_CODE2 资源） | (기본값, exe에 V_CODE2 리소스 없음)
, nama meragukan | 、名前が不確か | ，名称存疑 | , 이름이 불확실
, names doubtful | 、名前が不確か | ，名称存疑 | , 이름이 불확실
Password arsip INT | INT アーカイブのパスワード | INT 压缩包密码 | INT 아카이브 비밀번호
INT archive password | INT アーカイブのパスワード | INT 压缩包密码 | INT 아카이브 비밀번호
Password dari resource V_CODE2 pada exe. Nama file di indeks {0} arsip .int terenkripsi dibaca dengan password ini. | exe の V_CODE2 リソースから得たパスワードです。暗号化された {0} 個の .int アーカイブのインデックス内のファイル名を、このパスワードで読み取りました。 | 来自 exe 的 V_CODE2 资源的密码。已用它读取 {0} 个加密 .int 压缩包索引中的文件名。 | exe의 V_CODE2 리소스에서 가져온 비밀번호입니다. 암호화된 .int 아카이브 {0}개의 인덱스에 있는 파일 이름을 이 비밀번호로 읽었습니다.
Password from the exe's V_CODE2 resource. File names in {0} encrypted .int archive(s) read with it. | exe の V_CODE2 リソースから得たパスワードです。暗号化された {0} 個の .int アーカイブのインデックス内のファイル名を、このパスワードで読み取りました。 | 来自 exe 的 V_CODE2 资源的密码。已用它读取 {0} 个加密 .int 压缩包索引中的文件名。 | exe의 V_CODE2 리소스에서 가져온 비밀번호입니다. 암호화된 .int 아카이브 {0}개의 인덱스에 있는 파일 이름을 이 비밀번호로 읽었습니다.
Arsip .int terenkripsi ditemukan tetapi password tidak bisa dipulihkan. Sertakan file .exe game di folder yang sama. | 暗号化された .int アーカイブが見つかりましたが、パスワードを復元できませんでした。ゲームの .exe を同じフォルダーに入れてください。 | 发现加密的 .int 压缩包，但无法恢复密码。请把游戏的 .exe 放在同一文件夹中。 | 암호화된 .int 아카이브를 찾았지만 비밀번호를 복구할 수 없습니다. 게임의 .exe를 같은 폴더에 넣어 주세요.
Encrypted .int archives found but the password could not be recovered. Include the game's .exe in the folder. | 暗号化された .int アーカイブが見つかりましたが、パスワードを復元できませんでした。ゲームの .exe を同じフォルダーに入れてください。 | 发现加密的 .int 压缩包，但无法恢复密码。请把游戏的 .exe 放在同一文件夹中。 | 암호화된 .int 아카이브를 찾았지만 비밀번호를 복구할 수 없습니다. 게임의 .exe를 같은 폴더에 넣어 주세요.
Password arsip NOA | NOA アーカイブのパスワード | NOA 压缩包密码 | NOA 아카이브 비밀번호
NOA archive password | NOA アーカイブのパスワード | NOA 压缩包密码 | NOA 아카이브 비밀번호
Password dari resource IDR_COTOMI pada exe. | exe の IDR_COTOMI リソースから得たパスワードです。 | 来自 exe 的 IDR_COTOMI 资源的密码。 | exe의 IDR_COTOMI 리소스에서 가져온 비밀번호입니다.
Password from the exe's IDR_COTOMI resource. | exe の IDR_COTOMI リソースから得たパスワードです。 | 来自 exe 的 IDR_COTOMI 资源的密码。 | exe의 IDR_COTOMI 리소스에서 가져온 비밀번호입니다.
Arsip NOA ditemukan tetapi password tidak ditemukan di exe (mungkin tidak terenkripsi, atau exe tidak ada/terbungkus). Arsip tak terenkripsi dibuka tanpa password. | NOA アーカイブが見つかりましたが、exe にパスワードがありません (暗号化されていないか、exe がないかパックされている可能性があります)。暗号化されていないアーカイブはパスワードなしで開けます。 | 发现 NOA 压缩包，但 exe 中没有密码（可能未加密，或 exe 缺失/已加壳）。未加密的压缩包无需密码即可打开。 | NOA 아카이브를 찾았지만 exe에 비밀번호가 없습니다 (암호화되지 않았거나, exe가 없거나 패킹되었을 수 있습니다). 암호화되지 않은 아카이브는 비밀번호 없이 열립니다.
NOA archives found but no password in the exe (maybe not encrypted, or the exe is missing/packed). Unencrypted archives open without a password. | NOA アーカイブが見つかりましたが、exe にパスワードがありません (暗号化されていないか、exe がないかパックされている可能性があります)。暗号化されていないアーカイブはパスワードなしで開けます。 | 发现 NOA 压缩包，但 exe 中没有密码（可能未加密，或 exe 缺失/已加壳）。未加密的压缩包无需密码即可打开。 | NOA 아카이브를 찾았지만 exe에 비밀번호가 없습니다 (암호화되지 않았거나, exe가 없거나 패킹되었을 수 있습니다). 암호화되지 않은 아카이브는 비밀번호 없이 열립니다.
Laporan Pencari Kunci | キーファインダーレポート | 密钥查找报告 | 키 파인더 보고서
Key Finder Report | キーファインダーレポート | 密钥查找报告 | 키 파인더 보고서
File terenkripsi ( | 暗号化ファイル ( | 加密文件 ( | 암호화된 파일 (
Encrypted files ( | 暗号化ファイル ( | 加密文件 ( | 암호화된 파일 (
Bukan skrip scn | scn スクリプトではありません | 不是 scn 脚本 | scn 스크립트가 아닙니다
Format gambar tidak didukung | サポートされていない画像形式です | 不支持的图片格式 | 지원하지 않는 이미지 형식입니다
Gambar tidak bisa dibaca | 画像を読み込めません | 无法读取图片 | 이미지를 읽을 수 없습니다
Gagal menyandikan gambar | 画像のエンコードに失敗しました | 图片编码失败 | 이미지 인코딩에 실패했습니다
Memori tidak cukup untuk gambar ini (coba kecilkan ukurannya) | この画像にはメモリが足りません (サイズを小さくしてください) | 内存不足，无法处理此图片（请缩小尺寸） | 이 이미지를 처리할 메모리가 부족합니다 (크기를 줄여 보세요)
Bukan teks {0} yang valid (pilih penyandian lain atau aktifkan Ganti karakter rusak) | 有効な {0} テキストではありません (別のエンコードを選ぶか、「壊れた文字を置換」を有効にしてください) | 不是有效的 {0} 文本（请选择其他编码，或启用“替换损坏字符”） | 올바른 {0} 텍스트가 아닙니다 (다른 인코딩을 선택하거나 '깨진 문자 바꾸기'를 켜세요)
Bukan teks UTF-8 yang valid | 有効な UTF-8 テキストではありません | 不是有效的 UTF-8 文本 | 올바른 UTF-8 텍스트가 아닙니다
Ada karakter yang tidak ada di {0} (aktifkan Ganti karakter rusak untuk menggantinya dengan ?) | {0} にない文字があります (「壊れた文字を置換」を有効にすると ? に置き換えられます) | 有 {0} 中不存在的字符（启用“替换损坏字符”后将替换为 ?） | {0}에 없는 문자가 있습니다 ('깨진 문자 바꾸기'를 켜면 ?로 바뀝니다)
File terlalu besar untuk file teks | ファイルがテキストファイルとしては大きすぎます | 文件过大，无法作为文本文件处理 | 텍스트 파일로 쓰기에는 파일이 너무 큽니다
OGG (Opus) memerlukan Android 10 ke atas | OGG (Opus) には Android 10 以降が必要です | OGG (Opus) 需要 Android 10 或更高版本 | OGG (Opus)에는 Android 10 이상이 필요합니다
Perangkat ini tidak punya encoder {0} | この端末には {0} エンコーダーがありません | 此设备没有 {0} 编码器 | 이 기기에는 {0} 인코더가 없습니다
Encoder menolak pengaturan ini: {0} | エンコーダーがこの設定を拒否しました: {0} | 编码器拒绝了此设置：{0} | 인코더가 이 설정을 거부했습니다: {0}
Gagal membuat file Output: {0} | 出力ファイルを作成できませんでした: {0} | 创建输出文件失败：{0} | 출력 파일을 만들지 못했습니다: {0}
Encoder tidak merespons | エンコーダーが応答しません | 编码器无响应 | 인코더가 응답하지 않습니다
Buffer encoder tidak tersedia | エンコーダーのバッファーが利用できません | 编码器缓冲区不可用 | 인코더 버퍼를 사용할 수 없습니다
Buffer encoder terlalu kecil | エンコーダーのバッファーが小さすぎます | 编码器缓冲区过小 | 인코더 버퍼가 너무 작습니다
Audio kosong atau tidak bisa disandikan | 音声が空か、エンコードできません | 音频为空或无法编码 | 오디오가 비어 있거나 인코딩할 수 없습니다
Format file tidak didukung ({0}) | サポートされていないファイル形式です ({0}) | 不支持的文件格式 ({0}) | 지원하지 않는 파일 형식입니다 ({0})
Tidak ada trek audio di file ini | このファイルに音声トラックがありません | 此文件中没有音轨 | 이 파일에 오디오 트랙이 없습니다
Trek audio tidak dikenal | 不明な音声トラックです | 未知的音轨 | 알 수 없는 오디오 트랙입니다
Perangkat tidak bisa mendekode {0} | この端末では {0} をデコードできません | 此设备无法解码 {0} | 이 기기에서는 {0}을(를) 디코딩할 수 없습니다
Gagal memulai decoder {0}: {1} | {0} デコーダーの起動に失敗しました: {1} | 启动 {0} 解码器失败：{1} | {0} 디코더를 시작하지 못했습니다: {1}
Buffer decoder tidak tersedia | デコーダーのバッファーが利用できません | 解码器缓冲区不可用 | 디코더 버퍼를 사용할 수 없습니다
Tidak ada data audio yang bisa didekode | デコードできる音声データがありません | 没有可解码的音频数据 | 디코딩할 오디오 데이터가 없습니다
Shader GL gagal dikompilasi | GL シェーダーのコンパイルに失敗しました | GL 着色器编译失败 | GL 셰이더 컴파일에 실패했습니다
EGL tidak bisa diinisialisasi | EGL を初期化できません | 无法初始化 EGL | EGL을 초기화할 수 없습니다
Konfigurasi EGL tidak ditemukan | EGL の設定が見つかりません | 未找到 EGL 配置 | EGL 구성을 찾을 수 없습니다
EGL gagal dipakai | EGL の使用に失敗しました | EGL 使用失败 | EGL 사용에 실패했습니다
uniform mat4 uMat;\nattribute vec4 aPos;\nattribute vec4 aTex;\nvarying vec2 vTex;\nvoid main() { gl_Position = aPos; vTex = (uMat * aTex).xy; } | uniform mat4 uMat;\nattribute vec4 aPos;\nattribute vec4 aTex;\nvarying vec2 vTex;\nvoid main() { gl_Position = aPos; vTex = (uMat * aTex).xy; } | uniform mat4 uMat;\nattribute vec4 aPos;\nattribute vec4 aTex;\nvarying vec2 vTex;\nvoid main() { gl_Position = aPos; vTex = (uMat * aTex).xy; } | uniform mat4 uMat;\nattribute vec4 aPos;\nattribute vec4 aTex;\nvarying vec2 vTex;\nvoid main() { gl_Position = aPos; vTex = (uMat * aTex).xy; }
#extension GL_OES_EGL_image_external : require\nprecision mediump float;\nvarying vec2 vTex;\nuniform samplerExternalOES sTex;\nvoid main() { gl_FragColor = texture2D(sTex, vTex); } | #extension GL_OES_EGL_image_external : require\nprecision mediump float;\nvarying vec2 vTex;\nuniform samplerExternalOES sTex;\nvoid main() { gl_FragColor = texture2D(sTex, vTex); } | #extension GL_OES_EGL_image_external : require\nprecision mediump float;\nvarying vec2 vTex;\nuniform samplerExternalOES sTex;\nvoid main() { gl_FragColor = texture2D(sTex, vTex); } | #extension GL_OES_EGL_image_external : require\nprecision mediump float;\nvarying vec2 vTex;\nuniform samplerExternalOES sTex;\nvoid main() { gl_FragColor = texture2D(sTex, vTex); }
Program GL gagal di-link | GLプログラムのリンクに失敗しました | GL 程序链接失败 | GL 프로그램 링크에 실패했습니다
Frame video tidak sampai ke GL (timeout) | ビデオフレームがGLに届きませんでした(タイムアウト) | 视频帧未能到达 GL(超时) | 비디오 프레임이 GL에 도달하지 않았습니다(시간 초과)
Tidak ada trek video di file ini | このファイルにビデオトラックがありません | 此文件中没有视频轨道 | 이 파일에 비디오 트랙이 없습니다
Trek video tidak dikenal | 不明なビデオトラックです | 未知的视频轨道 | 알 수 없는 비디오 트랙입니다
Ukuran video tidak diketahui | ビデオのサイズが不明です | 视频尺寸未知 | 비디오 크기를 알 수 없습니다
Perangkat ini tidak punya encoder video {0} | この端末には{0}ビデオエンコーダーがありません | 此设备没有 {0} 视频编码器 | 이 기기에는 {0} 비디오 인코더가 없습니다
Encoder video menolak pengaturan ini ({0}x{1}, {2} kbps): {3} | ビデオエンコーダーがこの設定を拒否しました({0}x{1}, {2} kbps): {3} | 视频编码器拒绝了此设置({0}x{1}, {2} kbps):{3} | 비디오 인코더가 이 설정을 거부했습니다({0}x{1}, {2} kbps): {3}
Perangkat tidak bisa mendekode video {0} | この端末では{0}ビデオをデコードできません | 此设备无法解码 {0} 视频 | 이 기기에서는 {0} 비디오를 디코딩할 수 없습니다
Gagal memulai decoder video {0}: {1} | {0}ビデオデコーダーの起動に失敗しました: {1} | 启动 {0} 视频解码器失败:{1} | {0} 비디오 디코더를 시작하지 못했습니다: {1}
Encoder video tidak merespons | ビデオエンコーダーが応答しません | 视频编码器无响应 | 비디오 인코더가 응답하지 않습니다
Tidak ada frame video yang berhasil disandikan | エンコードできたビデオフレームがありません | 没有成功编码的视频帧 | 인코딩된 비디오 프레임이 없습니다
Trek video hasil tidak ditemukan | 出力のビデオトラックが見つかりません | 找不到输出的视频轨道 | 출력 비디오 트랙을 찾을 수 없습니다
Trek audio tidak ditemukan | オーディオトラックが見つかりません | 找不到音频轨道 | 오디오 트랙을 찾을 수 없습니다
Filename encoding | ファイル名のエンコーディング | 文件名编码 | 파일 이름 인코딩
Encoding nama file | ファイル名のエンコーディング | 文件名编码 | 파일 이름 인코딩
Auto (default of this format) | 自動(この形式の既定) | 自动(此格式的默认值) | 자동(이 형식의 기본값)
Auto (bawaan format ini) | 自動(この形式の既定) | 自动(此格式的默认值) | 자동(이 형식의 기본값)
GBK (Simplified Chinese) | GBK(簡体字中国語) | GBK(简体中文) | GBK(중국어 간체)
GBK (Mandarin Sederhana) | GBK(簡体字中国語) | GBK(简体中文) | GBK(중국어 간체)
Big5 (Traditional Chinese) | Big5(繁体字中国語) | Big5(繁体中文) | Big5(중국어 번체)
Big5 (Mandarin Tradisional) | Big5(繁体字中国語) | Big5(繁体中文) | Big5(중국어 번체)
Tidak bisa membaca | 読み取れません | 无法读取 | 읽을 수 없습니다
Data Huffman NeXAS habis | NeXAS のハフマンデータが不足しています | NeXAS 哈夫曼数据已耗尽 | NeXAS 허프만 데이터가 부족합니다
Pohon Huffman NeXAS tidak valid | NeXAS のハフマンツリーが無効です | NeXAS 哈夫曼树无效 | NeXAS 허프만 트리가 올바르지 않습니다
Bukan skrip NeXAS | NeXAS スクリプトではありません | 不是 NeXAS 脚本 | NeXAS 스크립트가 아닙니다
Bukan skrip NeXAS (kepala tidak valid) | NeXAS スクリプトではありません(ヘッダーが無効) | 不是 NeXAS 脚本(头部无效) | NeXAS 스크립트가 아닙니다(헤더가 올바르지 않음)
Blok teks NeXAS tidak ditemukan | NeXAS のテキストブロックが見つかりません | 找不到 NeXAS 文本块 | NeXAS 텍스트 블록을 찾을 수 없습니다
Tidak ada teks non-ASCII | ASCII 以外のテキストがありません | 没有非 ASCII 文本 | ASCII가 아닌 텍스트가 없습니다
bad response format | 応答形式が不正です | 响应格式错误 | 응답 형식이 올바르지 않습니다
into {0}. Output only the translation, without any explanation or extra text. Keep line breaks and any symbols or placeholders unchanged.\n\n | {0}へ翻訳してください。翻訳文のみを出力し、説明や余計なテキストは付けないでください。改行および記号やプレースホルダーはそのまま保持してください。\n\n | 翻译成{0}。只输出译文,不要任何解释或多余文字。保持换行以及所有符号和占位符不变。\n\n | {0}(으)로 번역하세요. 설명이나 불필요한 텍스트 없이 번역문만 출력하세요. 줄바꿈과 모든 기호 및 자리표시자는 그대로 유지하세요.\n\n
bad response | 応答が不正です | 响应错误 | 응답이 올바르지 않습니다
empty response | 応答が空です | 响应为空 | 응답이 비어 있습니다
{0}: bad response | {0}: 応答が不正です | {0}:响应错误 | {0}: 응답이 올바르지 않습니다
google: bad response | google: 応答が不正です | google:响应错误 | google: 응답이 올바르지 않습니다
google: HTTP {0} | google: HTTP {0} | google:HTTP {0} | google: HTTP {0}
Lingva: no server | Lingva: サーバーがありません | Lingva:没有服务器 | Lingva: 서버가 없습니다
Simplified Chinese | 簡体字中国語 | 简体中文 | 중국어 간체
Traditional Chinese | 繁体字中国語 | 繁体中文 | 중국어 번체
the source language (detect it) | 原文の言語(自動検出) | 源语言(自动检测) | 원문 언어(자동 감지)
Rules:\n- Tokens that look like QX0XQ, QX1XQ are placeholders: copy them exactly, never translate, remove, split or add them.\n | ルール:\n- QX0XQ、QX1XQ のようなトークンはプレースホルダーです。そのままコピーし、翻訳・削除・分割・追加をしないでください。\n | 规则:\n- 形如 QX0XQ、QX1XQ 的标记是占位符:请原样复制,切勿翻译、删除、拆分或添加。\n | 규칙:\n- QX0XQ, QX1XQ 같은 토큰은 자리표시자입니다. 그대로 복사하고 번역, 삭제, 분리, 추가를 하지 마세요.\n
- Keep line breaks and leading/trailing spaces. Keep names and honorific style consistent. Translate naturally for game dialogue.\n | - 改行と前後の空白を保持してください。名前や敬称のスタイルは統一してください。ゲームの会話として自然に翻訳してください。\n | - 保留换行以及首尾空格。人名和敬称风格保持一致。按游戏对话的方式自然翻译。\n | - 줄바꿈과 앞뒤 공백을 유지하세요. 이름과 존칭 스타일을 일관되게 하세요. 게임 대사답게 자연스럽게 번역하세요.\n
- Do not add notes. Return only JSON: {"translations": [...]} with exactly the same number of strings in the same order.\n | - 注釈は付けないでください。JSON のみを返してください: {"translations": [...]}。文字列の数と順序は完全に同じにしてください。\n | - 不要添加注释。只返回 JSON:{"translations": [...]},字符串数量和顺序必须完全一致。\n | - 주석을 달지 마세요. JSON만 반환하세요: {"translations": [...]}. 문자열의 개수와 순서가 완전히 같아야 합니다.\n
- Style: casual, colloquial everyday speech as spoken by the characters.\n | - スタイル: キャラクターが話すような、くだけた日常会話の口調。\n | - 风格:口语化、随意,如角色日常说话的语气。\n | - 스타일: 등장인물이 말하는 듯한 편안한 일상 구어체.\n
- Style: polite and formal.\n | - スタイル: 丁寧でフォーマルな口調。\n | - 风格:礼貌、正式。\n | - 스타일: 공손하고 격식 있는 말투.\n
- Style: stay close to the source wording (literal), but still grammatical.\n | - スタイル: 原文の表現に近く(直訳調)、かつ文法的に正しく。\n | - 风格:贴近原文措辞(直译),但语法正确。\n | - 스타일: 원문 표현에 가깝게(직역투) 하되 문법에 맞게.\n
- Style: natural and fluent, as a professional localizer would write.\n | - スタイル: プロのローカライザーが書くような、自然で流暢な文章。\n | - 风格:自然流畅,如专业本地化人员所写。\n | - 스타일: 전문 현지화 작가가 쓴 듯 자연스럽고 유창하게.\n
- The input may be an object {"context_before": [...], "strings": [...]}. context_before holds the preceding lines for context only: never translate or return them; translate only "strings".\n | - 入力は {"context_before": [...], "strings": [...]} というオブジェクトの場合があります。context_before は文脈用の直前の行です。翻訳も返却もせず、"strings" のみ翻訳してください。\n | - 输入可能是对象 {"context_before": [...], "strings": [...]}。context_before 是仅供参考的前文:不要翻译也不要返回,只翻译 "strings"。\n | - 입력이 {"context_before": [...], "strings": [...]} 형태의 객체일 수 있습니다. context_before는 문맥용 이전 줄이므로 번역하거나 반환하지 말고 "strings"만 번역하세요.\n
Notes about this game (context, tone, characters):\n | このゲームに関するメモ(背景、トーン、キャラクター):\n | 关于此游戏的说明(背景、语气、角色):\n | 이 게임에 대한 메모(배경, 분위기, 등장인물):\n
Glossary (use these translations exactly whenever the source term appears):\n | 用語集(原文にこれらの用語が出てきたら、必ずこの訳を使用):\n | 术语表(原文出现这些术语时,必须使用这些译法):\n | 용어집(원문에 이 용어가 나오면 반드시 이 번역을 사용):\n
Gemini: empty response (blocked?) | Gemini: 応答が空です(ブロックされた可能性あり) | Gemini:响应为空(可能被拦截?) | Gemini: 응답이 비어 있습니다(차단됨?)
Gemini: empty response | Gemini: 応答が空です | Gemini:响应为空 | Gemini: 응답이 비어 있습니다
Claude: empty response | Claude: 応答が空です | Claude:响应为空 | Claude: 응답이 비어 있습니다
no model list | モデル一覧がありません | 没有模型列表 | 모델 목록이 없습니다
Ukuran mdf tidak valid | mdf のサイズが無効です | mdf 大小无效 | mdf 크기가 올바르지 않습니다
Dekompresi mdf gagal | mdf の展開に失敗しました | mdf 解压失败 | mdf 압축 해제에 실패했습니다
Array PSB tidak valid | PSB の配列が無効です | PSB 数组无效 | PSB 배열이 올바르지 않습니다
Bukan PSB | PSB ではありません | 不是 PSB | PSB가 아닙니다
Versi PSB belum didukung ({0}) | PSB のバージョンは未対応です({0}) | 尚不支持的 PSB 版本({0}) | 지원되지 않는 PSB 버전입니다({0})
Header PSB tidak valid | PSB のヘッダーが無効です | PSB 头部无效 | PSB 헤더가 올바르지 않습니다
Tabel nama PSB rusak | PSB の名前テーブルが壊れています | PSB 名称表已损坏 | PSB 이름 테이블이 손상되었습니다
PSB terlalu dalam | PSB の階層が深すぎます | PSB 嵌套过深 | PSB 계층이 너무 깊습니다
Tipe PSB tidak dikenal: {0} | 不明な PSB タイプ: {0} | 未知的 PSB 类型:{0} | 알 수 없는 PSB 타입: {0}
pickle: MARK tidak ada | pickle: MARK がありません | pickle:缺少 MARK | pickle: MARK가 없습니다
pickle terpotong | pickle が途中で切れています | pickle 被截断 | pickle이 중간에 잘렸습니다
pickle: APPEND ke tipe tak dikenal | pickle: 不明な型への APPEND | pickle:对未知类型执行 APPEND | pickle: 알 수 없는 타입에 APPEND
pickle: SETITEMS ke tipe tak dikenal | pickle: 不明な型への SETITEMS | pickle:对未知类型执行 SETITEMS | pickle: 알 수 없는 타입에 SETITEMS
Opcode pickle tidak didukung: 0x{0} | 未対応の pickle オペコードです: 0x{0} | 不支持的 pickle 操作码:0x{0} | 지원되지 않는 pickle 옵코드입니다: 0x{0}
Bukan file aset RPGM terenkripsi | 暗号化された RPGM アセットファイルではありません | 不是加密的 RPGM 资源文件 | 암호화된 RPGM 에셋 파일이 아닙니다
# FuruArc translation v1\n | # FuruArc translation v1\n | # FuruArc translation v1\n | # FuruArc translation v1\n
# Ubah hanya baris [T]. Baris [O] adalah teks asli (jangan diubah). Pisahkan blok dengan baris kosong.\n\n | # [T] 行のみ編集してください。[O] 行は原文です(変更しないでください)。ブロックは空行で区切ります。\n\n | # 请只修改 [T] 行。[O] 行是原文(请勿修改)。块之间用空行分隔。\n\n | # [T] 줄만 수정하세요. [O] 줄은 원문입니다(수정하지 마세요). 블록은 빈 줄로 구분합니다.\n\n
# FuruArc draft | # FuruArc draft | # FuruArc draft | # FuruArc draft
# GameArc draft | # GameArc draft | # GameArc draft | # GameArc draft
# FuruArc draft\n | # FuruArc draft\n | # FuruArc draft\n | # FuruArc draft\n
FuruArc translation v1 | FuruArc translation v1 | FuruArc translation v1 | FuruArc translation v1
JSON VNTP hanya untuk dibaca penerjemah; tidak bisa diimpor. Impor berkas JSON/CSV/TXT dari ekspor FuruArc. | VNTP の JSON は翻訳者の閲覧専用で、インポートできません。FuruArc のエクスポートによる JSON/CSV/TXT ファイルをインポートしてください。 | VNTP JSON 仅供译者阅读,无法导入。请导入 FuruArc 导出的 JSON/CSV/TXT 文件。 | VNTP JSON은 번역가가 읽기 전용으로만 쓰며 가져올 수 없습니다. FuruArc에서 내보낸 JSON/CSV/TXT 파일을 가져오세요.
JSON: kunci "entries" tidak ada | JSON: "entries" キーがありません | JSON:缺少 "entries" 键 | JSON: "entries" 키가 없습니다
JSON: bentuk berkas tidak dikenali | JSON: ファイル構造を認識できません | JSON:无法识别文件结构 | JSON: 파일 구조를 인식할 수 없습니다
Slot data tidak ada | データスロットがありません | 没有数据槽 | 데이터 슬롯이 없습니다
Header rpyc rusak | rpyc のヘッダーが壊れています | rpyc 头部已损坏 | rpyc 헤더가 손상되었습니다
Bukan file rpyc Ren'Py | Ren'Py の rpyc ファイルではありません | 不是 Ren'Py 的 rpyc 文件 | Ren'Py rpyc 파일이 아닙니다
Struktur rpyc tidak dikenali | rpyc の構造を認識できません | 无法识别 rpyc 结构 | rpyc 구조를 인식할 수 없습니다
\n# Decompiled by FuruArc (port of unrpyc: https://github.com/CensoredUsername/unrpyc)\n | \n# Decompiled by FuruArc (port of unrpyc: https://github.com/CensoredUsername/unrpyc)\n | \n# Decompiled by FuruArc (port of unrpyc: https://github.com/CensoredUsername/unrpyc)\n | \n# Decompiled by FuruArc (port of unrpyc: https://github.com/CensoredUsername/unrpyc)\n
Unknown AST node: {0} | Unknown AST node: {0} | Unknown AST node: {0} | Unknown AST node: {0}
# [FuruArc] testcase {0} tidak didekompilasi | # [FuruArc] testcase {0} は逆コンパイルされていません | # [FuruArc] testcase {0} 未被反编译 | # [FuruArc] testcase {0}은(는) 디컴파일되지 않았습니다
show layer {0} | show layer {0} | show layer {0} | show layer {0}
Unmatched paired with {0} != {1} | Unmatched paired with {0} != {1} | Unmatched paired with {0} != {1} | Unmatched paired with {0} != {1}
translate {0} strings: | translate {0} strings: | translate {0} strings: | translate {0} strings:
"""

    const val T12 = """
# [FuruArc] screen {0} tidak didekompilasi (screen language) | # [FuruArc] screen {0} は逆コンパイルされていません(screen language) | # [FuruArc] screen {0} 未被反编译(screen language) | # [FuruArc] screen {0}은(는) 디컴파일되지 않았습니다(screen language)
Unknown ATL node: {0} | Unknown ATL node: {0} | Unknown ATL node: {0} | Unknown ATL node: {0}
Skrip biner | バイナリスクリプト | 二进制脚本 | 바이너리 스크립트
Teks 暗号 minimal 8 byte | 暗号テキストは最低 8 バイト必要です | 暗号文本至少需要 8 字节 | 暗号 텍스트는 최소 8바이트여야 합니다
LZSS terlalu pendek | LZSS データが短すぎます | LZSS 数据过短 | LZSS 데이터가 너무 짧습니다
LZSS: ukuran asli tidak wajar | LZSS: 元のサイズが不正です | LZSS:原始大小异常 | LZSS: 원본 크기가 비정상입니다
LZSS: data habis | LZSS: データが不足しています | LZSS:数据已耗尽 | LZSS: 데이터가 부족합니다
LZSS: referensi mundur tidak valid | LZSS: 後方参照が無効です | LZSS:回溯引用无效 | LZSS: 뒤쪽 참조가 올바르지 않습니다
Scene.pck ini terenkripsi dengan kunci exe. Isi opsi Kunci (hex 16 byte atau teks 暗号). | この Scene.pck は exe の鍵で暗号化されています。鍵オプションを入力してください(16 バイトの hex または暗号テキスト)。 | 此 Scene.pck 已用 exe 密钥加密。请填写密钥选项(16 字节 hex 或暗号文本)。 | 이 Scene.pck는 exe 키로 암호화되어 있습니다. 키 옵션을 입력하세요(16바이트 hex 또는 暗号 텍스트).
Kunci exe salah atau data scene rusak | exe の鍵が違うか、シーンデータが壊れています | exe 密钥错误或场景数据已损坏 | exe 키가 잘못되었거나 씬 데이터가 손상되었습니다
Bukan scene .dat Siglus | Siglus の scene .dat ではありません | 不是 Siglus 的 scene .dat | Siglus scene .dat가 아닙니다
Bukan skrip Silky .mes | Silky の .mes スクリプトではありません | 不是 Silky 的 .mes 脚本 | Silky .mes 스크립트가 아닙니다
Header Silky tidak valid | Silky のヘッダーが無効です | Silky 头部无效 | Silky 헤더가 올바르지 않습니다
String Silky terpotong | Silky の文字列が途中で切れています | Silky 字符串被截断 | Silky 문자열이 중간에 잘렸습니다
Instruksi Silky terpotong | Silky の命令が途中で切れています | Silky 指令被截断 | Silky 명령이 중간에 잘렸습니다
Skrip Silky rusak | Silky スクリプトが壊れています | Silky 脚本已损坏 | Silky 스크립트가 손상되었습니다
Ruby bersarang tidak diizinkan | ルビの入れ子は許可されていません | 不允许嵌套注音 | 루비 중첩은 허용되지 않습니다
Penutup ruby tanpa pembuka | 開始のないルビの終了があります | 有结束注音但缺少开始注音 | 시작 없이 루비 종료가 있습니다
Baris baru di dalam ruby tidak diizinkan | ルビ内の改行は許可されていません | 注音内不允许换行 | 루비 안의 줄바꿈은 허용되지 않습니다
Tidak bisa membaca file | ファイルを読み取れません | 无法读取文件 | 파일을 읽을 수 없습니다
Jenis file tidak didukung | 未対応のファイル形式です | 不支持的文件类型 | 지원되지 않는 파일 형식입니다
File terlalu besar | ファイルが大きすぎます | 文件过大 | 파일이 너무 큽니다
Bukan file CRX (kepala CRXG/CRXD tidak ditemukan) | CRX ファイルではありません(CRXG/CRXD ヘッダーが見つかりません) | 不是 CRX 文件(找不到 CRXG/CRXD 头部) | CRX 파일이 아닙니다(CRXG/CRXD 헤더를 찾을 수 없음)
XPCM mode {0} ({1}) belum didukung. Yang didukung: Ogg, PCM mentah, ADPCM | XPCM モード {0}({1})は未対応です。対応: Ogg、生 PCM、ADPCM | 尚不支持 XPCM 模式 {0}({1})。支持:Ogg、原始 PCM、ADPCM | XPCM 모드 {0}({1})은(는) 아직 지원되지 않습니다. 지원: Ogg, 원시 PCM, ADPCM
XPCM mode {0} tidak dikenal | 不明な XPCM モード {0} | 未知的 XPCM 模式 {0} | 알 수 없는 XPCM 모드 {0}
Bukan skrip WS2 | WS2 スクリプトではありません | 不是 WS2 脚本 | WS2 스크립트가 아닙니다
Bukan skrip WS2 yang dikenali (opcode tidak cocok V1–V3) | 認識できる WS2 スクリプトではありません(オペコードが V1~V3 に一致しません) | 不是可识别的 WS2 脚本(操作码不匹配 V1–V3) | 인식할 수 있는 WS2 스크립트가 아닙니다(옵코드가 V1–V3과 맞지 않음)
BURIKO ARC20 | BURIKO ARC20 | BURIKO ARC20 | BURIKO ARC20
Index BGI tidak valid | BGI のインデックスが無効です | BGI 索引无效 | BGI 인덱스가 올바르지 않습니다
Entri BGI di luar arsip: {0} | BGI のエントリーがアーカイブの範囲外です: {0} | BGI 条目超出压缩包范围:{0} | BGI 항목이 아카이브 범위를 벗어났습니다: {0}
Archive type | アーカイブの種類 | 压缩包类型 | 아카이브 종류
Tipe arsip | アーカイブの種類 | 压缩包类型 | 아카이브 종류
BURIKO ARC20 (v2, most games) | BURIKO ARC20(v2、ほとんどのゲーム) | BURIKO ARC20(v2,大多数游戏) | BURIKO ARC20(v2, 대부분의 게임)
BURIKO ARC20 (v2, kebanyakan game) | BURIKO ARC20(v2、ほとんどのゲーム) | BURIKO ARC20(v2,大多数游戏) | BURIKO ARC20(v2, 대부분의 게임)
PackFile (v1, old games) | PackFile(v1、古いゲーム) | PackFile(v1,旧游戏) | PackFile(v1, 오래된 게임)
PackFile (v1, game lama) | PackFile(v1、古いゲーム) | PackFile(v1,旧游戏) | PackFile(v1, 오래된 게임)
Choose v2 if you are not sure. Names: v2 max 95 bytes, v1 max 15 bytes. | わからない場合は v2 を選んでください。名前の長さ: v2 は最大 95 バイト、v1 は最大 15 バイト。 | 不确定时请选 v2。名称长度:v2 最多 95 字节,v1 最多 15 字节。 | 잘 모르면 v2를 선택하세요. 이름 길이: v2는 최대 95바이트, v1은 최대 15바이트.
Pilih v2 jika tidak mengetahuinya. Nama: v2 maks 95 byte, v1 maks 15 byte. | わからない場合は v2 を選んでください。名前の長さ: v2 は最大 95 バイト、v1 は最大 15 バイト。 | 不确定时请选 v2。名称长度:v2 最多 95 字节,v1 最多 15 字节。 | 잘 모르면 v2를 선택하세요. 이름 길이: v2는 최대 95바이트, v1은 최대 15바이트.
Decode DSC files (script/data) | DSC ファイルをデコード(スクリプト/データ) | 解码 DSC 文件(脚本/数据) | DSC 파일 디코딩(스크립트/데이터)
Dekode file DSC (skrip/data) | DSC ファイルをデコード(スクリプト/データ) | 解码 DSC 文件(脚本/数据) | DSC 파일 디코딩(스크립트/데이터)
Files starting with 'DSC FORMAT 1.00' are decompressed. Leave off to keep originals (needed for repacking). | 'DSC FORMAT 1.00' で始まるファイルを展開(解凍)します。オフにすると元のまま保持されます(再パックに必要)。 | 以 'DSC FORMAT 1.00' 开头的文件会被解压。关闭则保留原文件(重新打包时需要)。 | 'DSC FORMAT 1.00'으로 시작하는 파일의 압축을 해제합니다. 끄면 원본을 유지합니다(다시 묶을 때 필요).
File berawalan 'DSC FORMAT 1.00' didekompres. Matikan untuk menyimpan aslinya (perlu bila ingin dikemas ulang). | 'DSC FORMAT 1.00' で始まるファイルを展開(解凍)します。オフにすると元のまま保持されます(再パックに必要)。 | 以 'DSC FORMAT 1.00' 开头的文件会被解压。关闭则保留原文件(重新打包时需要)。 | 'DSC FORMAT 1.00'으로 시작하는 파일의 압축을 해제합니다. 끄면 원본을 유지합니다(다시 묶을 때 필요).
Nama terlalu panjang untuk v1 (maks 15 byte): {0} | v1 には名前が長すぎます(最大 15 バイト): {0} | 名称对 v1 来说过长(最多 15 字节):{0} | v1에는 이름이 너무 깁니다(최대 15바이트): {0}
Ukuran total melebihi 4 GB | 合計サイズが 4 GB を超えています | 总大小超过 4 GB | 총 크기가 4 GB를 초과합니다
Nama terlalu panjang (maks 95 byte): {0} | 名前が長すぎます(最大 95 バイト): {0} | 名称过长(最多 95 字节):{0} | 이름이 너무 깁니다(최대 95바이트): {0}
File terlalu kecil | ファイルが小さすぎます | 文件过小 | 파일이 너무 작습니다
Jumlah entri tidak valid | エントリー数が無効です | 条目数量无效 | 항목 수가 올바르지 않습니다
Arsip INT terenkripsi (ada __key__.dat): isi opsi Password dengan password game (bisa dicari di Pencari Kunci dari file .exe game) | INT アーカイブは暗号化されています(__key__.dat あり)。パスワードオプションにゲームのパスワードを入力してください(ゲームの .exe からキーファインダーで探せます) | INT 压缩包已加密(存在 __key__.dat):请在密码选项中填写游戏密码(可用密钥查找器从游戏的 .exe 中查找) | INT 아카이브가 암호화되어 있습니다(__key__.dat 있음). 비밀번호 옵션에 게임 비밀번호를 입력하세요(키 파인더로 게임 .exe에서 찾을 수 있습니다)
Password salah atau indeks INT tidak cocok | パスワードが違うか、INT のインデックスが一致しません | 密码错误或 INT 索引不匹配 | 비밀번호가 틀렸거나 INT 인덱스가 일치하지 않습니다
Index INT tidak terbaca (kemungkinan terenkripsi, butuh kunci game) | INT のインデックスを読み取れません(暗号化されている可能性があり、ゲームのキーが必要です) | 无法读取 INT 索引(可能已加密,需要游戏密钥) | INT 인덱스를 읽을 수 없습니다(암호화되었을 수 있으며 게임 키가 필요합니다)
Index di luar arsip | インデックスがアーカイブの範囲外です | 索引超出压缩包范围 | 인덱스가 아카이브 범위를 벗어났습니다
Password salah | パスワードが違います | 密码错误 | 비밀번호가 틀렸습니다
Password (encrypted INT) | パスワード(INT 暗号化) | 密码(加密的 INT) | 비밀번호(암호화된 INT)
Password (INT terenkripsi) | パスワード(INT 暗号化) | 密码(加密的 INT) | 비밀번호(암호화된 INT)
Only for archives with __key__.dat. Use Key Finder on the game's .exe. | __key__.dat があるアーカイブ専用です。ゲームの .exe に対してキーファインダーを使ってください。 | 仅适用于带有 __key__.dat 的压缩包。请对游戏的 .exe 使用密钥查找器。 | __key__.dat이 있는 아카이브 전용입니다. 게임 .exe에 키 파인더를 사용하세요.
Hanya untuk arsip ber-__key__.dat. Cari lewat Pencari Kunci pada .exe game. | __key__.dat があるアーカイブ専用です。ゲームの .exe に対してキーファインダーを使ってください。 | 仅适用于带有 __key__.dat 的压缩包。请对游戏的 .exe 使用密钥查找器。 | __key__.dat이 있는 아카이브 전용입니다. 게임 .exe에 키 파인더를 사용하세요.
Name field size | 名前フィールドのサイズ | 名称字段大小 | 이름 필드 크기
Ukuran kolom nama | 名前フィールドのサイズ | 名称字段大小 | 이름 필드 크기
64 bytes (0x40, most games) | 64 バイト(0x40、ほとんどのゲーム) | 64 字节(0x40,大多数游戏) | 64바이트(0x40, 대부분의 게임)
64 byte (0x40, kebanyakan game) | 64 バイト(0x40、ほとんどのゲーム) | 64 字节(0x40,大多数游戏) | 64바이트(0x40, 대부분의 게임)
32 bytes (0x20, old games) | 32 バイト(0x20、古いゲーム) | 32 字节(0x20,旧游戏) | 32바이트(0x20, 오래된 게임)
32 byte (0x20, game lama) | 32 バイト(0x20、古いゲーム) | 32 字节(0x20,旧游戏) | 32바이트(0x20, 오래된 게임)
Choose 64 if you are not sure. | わからない場合は 64 を選んでください。 | 不确定时请选 64。 | 잘 모르면 64를 선택하세요.
Pilih 64 jika tidak mengetahuinya. | わからない場合は 64 を選んでください。 | 不确定时请选 64。 | 잘 모르면 64를 선택하세요.
Nama terlalu panjang (maks {0} byte): {1} | 名前が長すぎます(最大 {0} バイト): {1} | 名称过长(最多 {0} 字节):{1} | 이름이 너무 깁니다(최대 {0}바이트): {1}
CRM (Adv32 / Circus) | CRM (Adv32 / Circus) | CRM (Adv32 / Circus) | CRM (Adv32 / Circus)
Jumlah entri CRM tidak valid | CRM のエントリー数が無効です | CRM 条目数量无效 | CRM 항목 수가 올바르지 않습니다
Index CRM tidak valid | CRM のインデックスが無効です | CRM 索引无效 | CRM 인덱스가 올바르지 않습니다
Tidak ada file | ファイルがありません | 没有文件 | 파일이 없습니다
Nama terlalu panjang (maks 23 byte): {0} | 名前が長すぎます(最大 23 バイト): {0} | 名称过长(最多 23 字节):{0} | 이름이 너무 깁니다(최대 23바이트): {0}
DAT (Adv32 / Circus) | DAT (Adv32 / Circus) | DAT (Adv32 / Circus) | DAT (Adv32 / Circus)
Name field width | 名前フィールドの幅 | 名称字段宽度 | 이름 필드 너비
Lebar kolom nama | 名前フィールドの幅 | 名称字段宽度 | 이름 필드 너비
60 bytes (VOICE.DAT of D.C. II) | 60 バイト(D.C. II の VOICE.DAT) | 60 字节(D.C. II 的 VOICE.DAT) | 60바이트(D.C. II의 VOICE.DAT)
60 byte (VOICE.DAT D.C. II) | 60 バイト(D.C. II の VOICE.DAT) | 60 字节(D.C. II 的 VOICE.DAT) | 60바이트(D.C. II의 VOICE.DAT)
Choose 60 if you are not sure. Names use backslash folders and must fit width-1 bytes. | わからない場合は 60 を選んでください。名前はバックスラッシュ区切りのフォルダーを使い、幅-1 バイトに収める必要があります。 | 不确定时请选 60。名称使用反斜杠分隔文件夹,且必须不超过 宽度-1 字节。 | 잘 모르면 60을 선택하세요. 이름은 백슬래시 폴더를 사용하며 너비-1바이트 안에 들어가야 합니다.
Pilih 60 jika tidak mengetahuinya. Nama memakai folder dengan backslash dan harus muat (lebar-1) byte. | わからない場合は 60 を選んでください。名前はバックスラッシュ区切りのフォルダーを使い、幅-1 バイトに収める必要があります。 | 不确定时请选 60。名称使用反斜杠分隔文件夹,且必须不超过 宽度-1 字节。 | 잘 모르면 60을 선택하세요. 이름은 백슬래시 폴더를 사용하며 너비-1바이트 안에 들어가야 합니다.
Index DAT (Circus) tidak valid | DAT(Circus)のインデックスが無効です | DAT(Circus)索引无效 | DAT(Circus) 인덱스가 올바르지 않습니다
Index DAT tidak valid | DAT のインデックスが無効です | DAT 索引无效 | DAT 인덱스가 올바르지 않습니다
Offset pertama tidak valid | 最初のオフセットが無効です | 第一个偏移量无效 | 첫 번째 오프셋이 올바르지 않습니다
Layout tidak cocok | レイアウトが一致しません | 布局不匹配 | 레이아웃이 일치하지 않습니다
Nama kosong/tidak valid | 名前が空か無効です | 名称为空或无效 | 이름이 비어 있거나 올바르지 않습니다
Offset tidak valid | オフセットが無効です | 偏移量无效 | 오프셋이 올바르지 않습니다
DAT Circus membutuhkan minimal 2 file | Circus の DAT には 2 個以上のファイルが必要です | Circus 的 DAT 至少需要 2 个文件 | Circus DAT에는 파일이 2개 이상 필요합니다
PCK (Adv32 / Circus) | PCK (Adv32 / Circus) | PCK (Adv32 / Circus) | PCK (Adv32 / Circus)
Index PCK tidak valid | PCK のインデックスが無効です | PCK 索引无效 | PCK 인덱스가 올바르지 않습니다
Entri PCK tidak valid | PCK のエントリーが無効です | PCK 条目无效 | PCK 항목이 올바르지 않습니다
Nama terlalu panjang (maks 55 byte): {0} | 名前が長すぎます(最大 55 バイト): {0} | 名称过长(最多 55 字节):{0} | 이름이 너무 깁니다(최대 55바이트): {0}
Index Escu:de tidak valid | Escu:de のインデックスが無効です | Escu:de 索引无效 | Escu:de 인덱스가 올바르지 않습니다
Entri Escu:de di luar arsip | Escu:de のエントリーがアーカイブの範囲外です | Escu:de 条目超出压缩包范围 | Escu:de 항목이 아카이브 범위를 벗어났습니다
Nama Escu:de tidak valid | Escu:de の名前が無効です | Escu:de 名称无效 | Escu:de 이름이 올바르지 않습니다
Data LZW terlalu pendek | LZW データが短すぎます | LZW 数据过短 | LZW 데이터가 너무 짧습니다
Ukuran LZW tidak valid | LZW のサイズが無効です | LZW 大小无效 | LZW 크기가 올바르지 않습니다
Data LZW habis | LZW データが不足しています | LZW 数据已耗尽 | LZW 데이터가 부족합니다
Lebar token LZW melebihi batas | LZW のトークン幅が上限を超えています | LZW 标记位宽超出限制 | LZW 토큰 너비가 한도를 초과했습니다
Kamus LZW penuh | LZW 辞書がいっぱいです | LZW 字典已满 | LZW 사전이 가득 찼습니다
Token LZW di luar batas: {0} | LZW トークンが範囲外です: {0} | LZW 标记超出范围:{0} | LZW 토큰이 범위를 벗어났습니다: {0}
Token LZW rusak | LZW トークンが壊れています | LZW 标记已损坏 | LZW 토큰이 손상되었습니다
BIN (FVP / Favorite) | BIN (FVP / Favorite) | BIN (FVP / Favorite) | BIN (FVP / Favorite)
Index BIN (Favorite) tidak valid | BIN(Favorite)のインデックスが無効です | BIN(Favorite)索引无效 | BIN(Favorite) 인덱스가 올바르지 않습니다
Header BIN tidak valid | BIN のヘッダーが無効です | BIN 头部无效 | BIN 헤더가 올바르지 않습니다
Offset nama tidak valid | 名前のオフセットが無効です | 名称偏移量无效 | 이름 오프셋이 올바르지 않습니다
Entri BIN tidak valid | BIN のエントリーが無効です | BIN 条目无效 | BIN 항목이 올바르지 않습니다
ARC (HexenHaus ARCC) | ARC (HexenHaus ARCC) | ARC (HexenHaus ARCC) | ARC (HexenHaus ARCC)
Seksi {0} tidak ditemukan di ARCC | ARCC にセクション {0} が見つかりません | ARCC 中找不到区段 {0} | ARCC에서 섹션 {0}을(를) 찾을 수 없습니다
Jumlah entri ARCC tidak valid | ARCC のエントリー数が無効です | ARCC 条目数量无效 | ARCC 항목 수가 올바르지 않습니다
Offset ADDR tidak valid | ADDR のオフセットが無効です | ADDR 偏移量无效 | ADDR 오프셋이 올바르지 않습니다
ARCC tidak berisi file | ARCC にファイルがありません | ARCC 中没有文件 | ARCC에 파일이 없습니다
Pack ARCC belum didukung | ARCC のパックは未対応です | 尚不支持打包 ARCC | ARCC 묶기는 아직 지원되지 않습니다
Header ODIO tidak valid | ODIO のヘッダーが無効です | ODIO 头部无效 | ODIO 헤더가 올바르지 않습니다
Indeks ODIO tidak valid | ODIO のインデックスが無効です | ODIO 索引无效 | ODIO 인덱스가 올바르지 않습니다
ODIO kosong | ODIO が空です | ODIO 为空 | ODIO가 비어 있습니다
Offset ODIO tidak berurutan | ODIO のオフセットが順序どおりではありません | ODIO 偏移量顺序不正确 | ODIO 오프셋이 순서대로 되어 있지 않습니다
Pack ODIO belum didukung | ODIO のパックは未対応です | 尚不支持打包 ODIO | ODIO 묶기는 아직 지원되지 않습니다
Jumlah entri WAG tidak valid | WAG のエントリー数が無効です | WAG 条目数量无效 | WAG 항목 수가 올바르지 않습니다
WAG tidak berisi entri yang terbaca | WAG に読み取れるエントリーがありません | WAG 中没有可读取的条目 | WAG에 읽을 수 있는 항목이 없습니다
Pack WAG belum didukung | WAG のパックは未対応です | 尚不支持打包 WAG | WAG 묶기는 아직 지원되지 않습니다
SCD (Yaneurao Itufuru) | SCD (Yaneurao Itufuru) | SCD (Yaneurao Itufuru) | SCD (Yaneurao Itufuru)
Index Itufuru tidak valid | Itufuru のインデックスが無効です | Itufuru 索引无效 | Itufuru 인덱스가 올바르지 않습니다
Entri Itufuru tidak valid | Itufuru のエントリーが無効です | Itufuru 条目无效 | Itufuru 항목이 올바르지 않습니다
Nama terlalu panjang (maks 12 byte): {0} | 名前が長すぎます(最大 12 バイト): {0} | 名称过长(最多 12 字节):{0} | 이름이 너무 깁니다(최대 12바이트): {0}
Versi Majiro tidak didukung | 未対応の Majiro バージョンです | 不支持的 Majiro 版本 | 지원되지 않는 Majiro 버전입니다
Index Majiro tidak valid | Majiroのインデックスが無効です | Majiro 索引无效 | Majiro 인덱스가 올바르지 않아요
Tabel Majiro tidak cocok | Majiroのテーブルが一致しません | Majiro 表不匹配 | Majiro 테이블이 일치하지 않아요
Entri Majiro tidak valid: {0} | Majiroのエントリが無効です: {0} | Majiro 条目无效：{0} | Majiro 항목이 올바르지 않아요: {0}
Majiro tidak berisi file | Majiroにファイルがありません | Majiro 不包含文件 | Majiro에 파일이 없어요
Index SAR/NSA tidak valid | SAR/NSAのインデックスが無効です | SAR/NSA 索引无效 | SAR/NSA 인덱스가 올바르지 않아요
Header SAR/NSA tidak valid | SAR/NSAのヘッダーが無効です | SAR/NSA 头部无效 | SAR/NSA 헤더가 올바르지 않아요
Nama tidak valid | 無効な名前です | 名称无效 | 이름이 올바르지 않아요
Entri tidak valid | 無効なエントリです | 条目无效 | 항목이 올바르지 않아요
Tipe kompresi tidak valid | 無効な圧縮タイプです | 压缩类型无效 | 압축 유형이 올바르지 않아요
Entri di luar arsip: {0} | エントリがアーカイブの範囲外です: {0} | 条目超出压缩包范围：{0} | 항목이 아카이브 범위를 벗어났어요: {0}
Kompresi NSA tipe {0} belum didukung | NSA圧縮タイプ {0} は未対応です | 尚不支持 NSA 压缩类型 {0} | NSA 압축 유형 {0}은(는) 아직 지원되지 않아요
SAR (arc.sar, no compression) | SAR (arc.sar、無圧縮) | SAR（arc.sar，无压缩） | SAR (arc.sar, 무압축)
SAR (arc.sar, tanpa kompresi) | SAR (arc.sar、無圧縮) | SAR（arc.sar，无压缩） | SAR (arc.sar, 무압축)
NSA (arc.nsa, stored) | NSA (arc.nsa、無圧縮) | NSA（arc.nsa，无压缩） | NSA (arc.nsa, 무압축)
NSA (arc.nsa, tanpa kompresi) | NSA (arc.nsa、無圧縮) | NSA（arc.nsa，无压缩） | NSA (arc.nsa, 무압축)
Choose SAR if you are not sure. Pick NSA if the game expects arc.nsa. Files are stored uncompressed. | よくわからない場合はSARを選んでください。ゲームがarc.nsaを必要とする場合はNSAを選びます。ファイルは無圧縮で保存されます。 | 不确定时请选择 SAR。游戏需要 arc.nsa 时请选择 NSA。文件将以未压缩方式存储。 | 잘 모르겠다면 SAR을 선택하세요. 게임이 arc.nsa를 요구하면 NSA를 선택하세요. 파일은 압축 없이 저장돼요.
Pilih SAR jika tidak mengetahuinya. Pilih NSA bila game memakai arc.nsa. Isi file disimpan tanpa kompresi. | よくわからない場合はSARを選んでください。ゲームがarc.nsaを必要とする場合はNSAを選びます。ファイルは無圧縮で保存されます。 | 不确定时请选择 SAR。游戏需要 arc.nsa 时请选择 NSA。文件将以未压缩方式存储。 | 잘 모르겠다면 SAR을 선택하세요. 게임이 arc.nsa를 요구하면 NSA를 선택하세요. 파일은 압축 없이 저장돼요.
Terlalu banyak file (maks 65535) | ファイルが多すぎます (最大65535) | 文件过多（最多 65535 个） | 파일이 너무 많아요 (최대 65535)
Nama terlalu panjang: {0} | 名前が長すぎます: {0} | 名称过长：{0} | 이름이 너무 길어요: {0}
NeXAS PAC | NeXAS PAC | NeXAS PAC | NeXAS PAC
Tanpa kompresi (varian 0) | 無圧縮 (バリアント0) | 无压缩（变体 0） | 무압축 (변형 0)
Files that do not shrink are stored raw. | 小さくならないファイルはそのまま保存されます。 | 无法缩小的文件将原样存储。 | 줄어들지 않는 파일은 원본 그대로 저장돼요.
File yang tidak mengecil disimpan mentah. | 小さくならないファイルはそのまま保存されます。 | 无法缩小的文件将原样存储。 | 줄어들지 않는 파일은 원본 그대로 저장돼요.
Huffman at end (like the game) | 末尾にHuffman (ゲームと同じ) | 末尾 Huffman（与游戏一致） | 끝에 Huffman (게임과 동일)
Huffman di akhir (seperti game) | 末尾にHuffman (ゲームと同じ) | 末尾 Huffman（与游戏一致） | 끝에 Huffman (게임과 동일)
Plain after header | ヘッダーの後にそのまま配置 | 头部之后为原始数据 | 헤더 뒤에 원본 그대로
Polos setelah header | ヘッダーの後にそのまま配置 | 头部之后为原始数据 | 헤더 뒤에 원본 그대로
Bukan arsip NeXAS PAC | NeXAS PACアーカイブではありません | 不是 NeXAS PAC 压缩包 | NeXAS PAC 아카이브가 아니에요
Panjang indeks NeXAS tidak valid | NeXASのインデックス長が無効です | NeXAS 索引长度无效 | NeXAS 인덱스 길이가 올바르지 않아요
Indeks NeXAS kosong atau rusak | NeXASのインデックスが空または破損しています | NeXAS 索引为空或已损坏 | NeXAS 인덱스가 비어 있거나 손상됐어요
Varian kompresi {0} ({1}) belum didukung: {2} | 圧縮バリアント {0} ({1}) は未対応です: {2} | 尚不支持压缩变体 {0}（{1}）：{2} | 압축 변형 {0}({1})은(는) 아직 지원되지 않아요: {2}
Entri terlalu besar | エントリが大きすぎます | 条目过大 | 항목이 너무 커요
Ukuran hasil dekompresi tidak cocok: {0} | 展開後のサイズが一致しません: {0} | 解压后大小不匹配：{0} | 압축 해제 후 크기가 일치하지 않아요: {0}
Nama terlalu panjang (maks. 63 byte): {0} | 名前が長すぎます (最大63バイト): {0} | 名称过长（最多 63 字节）：{0} | 이름이 너무 길어요 (최대 63바이트): {0}
Ukuran file berubah saat dikemas: {0} | パック中にファイルサイズが変わりました: {0} | 打包时文件大小发生变化：{0} | 묶는 중에 파일 크기가 변경됐어요: {0}
Arsip melebihi 4 GB | アーカイブが4 GBを超えています | 压缩包超过 4 GB | 아카이브가 4 GB를 초과해요
Password (encrypted NOA) | パスワード (暗号化NOA) | 密码（加密的 NOA） | 비밀번호 (암호화된 NOA)
Password (NOA terenkripsi) | パスワード (暗号化NOA) | 密码（加密的 NOA） | 비밀번호 (암호화된 NOA)
Only for BSHF-encrypted entries. Key Finder can read it from the game's .exe (IDR_COTOMI). | BSHF暗号化エントリ専用です。キー検索で、ゲームの.exe (IDR_COTOMI) から読み取れます。 | 仅用于 BSHF 加密的条目。密钥查找器可从游戏的 .exe（IDR_COTOMI）中读取。 | BSHF 암호화 항목 전용이에요. 키 찾기로 게임의 .exe(IDR_COTOMI)에서 읽을 수 있어요.
Hanya untuk entri terenkripsi BSHF. Pencari Kunci bisa membacanya dari .exe game (IDR_COTOMI). | BSHF暗号化エントリ専用です。キー検索で、ゲームの.exe (IDR_COTOMI) から読み取れます。 | 仅用于 BSHF 加密的条目。密钥查找器可从游戏的 .exe（IDR_COTOMI）中读取。 | BSHF 암호화 항목 전용이에요. 키 찾기로 게임의 .exe(IDR_COTOMI)에서 읽을 수 있어요.
Password (empty = no encryption) | パスワード (空欄 = 暗号化なし) | 密码（留空 = 不加密） | 비밀번호 (비워 두면 암호화 안 함)
Password (kosong = tanpa enkripsi) | パスワード (空欄 = 暗号化なし) | 密码（留空 = 不加密） | 비밀번호 (비워 두면 암호화 안 함)
Filled: every file is BSHF-encrypted with this password. Compression (ERISA) is not available when packing. | 入力した場合: すべてのファイルがこのパスワードでBSHF暗号化されます。パック時は圧縮 (ERISA) を利用できません。 | 填写后：所有文件都将用此密码进行 BSHF 加密。打包时无法使用压缩（ERISA）。 | 입력하면 모든 파일이 이 비밀번호로 BSHF 암호화돼요. 묶을 때는 압축(ERISA)을 사용할 수 없어요.
Diisi: semua file dienkripsi BSHF dengan password ini. Kompresi (ERISA) tidak tersedia saat kemas. | 入力した場合: すべてのファイルがこのパスワードでBSHF暗号化されます。パック時は圧縮 (ERISA) を利用できません。 | 填写后：所有文件都将用此密码进行 BSHF 加密。打包时无法使用压缩（ERISA）。 | 입력하면 모든 파일이 이 비밀번호로 BSHF 암호화돼요. 묶을 때는 압축(ERISA)을 사용할 수 없어요.
Bukan arsip NOA | NOAアーカイブではありません | 不是 NOA 压缩包 | NOA 아카이브가 아니에요
EMSAC-Binary Archive | EMSAC-Binary Archive | EMSAC-Binary Archive | EMSAC-Binary Archive
NOA kosong atau indeks tidak terbaca | NOAが空、またはインデックスを読み取れません | NOA 为空或无法读取索引 | NOA가 비어 있거나 인덱스를 읽을 수 없어요
Indeks NOA di luar arsip | NOAのインデックスがアーカイブの範囲外です | NOA 索引超出压缩包范围 | NOA 인덱스가 아카이브 범위를 벗어났어요
Catatan DirEntry tidak ditemukan | DirEntryレコードが見つかりません | 未找到 DirEntry 记录 | DirEntry 레코드를 찾을 수 없어요
Ukuran DirEntry tidak valid | DirEntryのサイズが無効です | DirEntry 大小无效 | DirEntry 크기가 올바르지 않아요
Jumlah entri NOA tidak valid | NOAのエントリ数が無効です | NOA 条目数量无效 | NOA 항목 수가 올바르지 않아요
Indeks NOA terpotong | NOAのインデックスが途中で切れています | NOA 索引被截断 | NOA 인덱스가 잘려 있어요
Indeks NOA rusak | NOAのインデックスが破損しています | NOA 索引已损坏 | NOA 인덱스가 손상됐어요
Nama NOA rusak | NOAの名前が破損しています | NOA 名称已损坏 | NOA 이름이 손상됐어요
Catatan filedata rusak: {0} | filedataレコードが破損しています: {0} | filedata 记录已损坏：{0} | filedata 레코드가 손상됐어요: {0}
Skema enkripsi 0x{0} belum didukung ({1}) | 暗号化方式 0x{0} は未対応です ({1}) | 尚不支持加密方案 0x{0}（{1}） | 암호화 방식 0x{0}({1})은(는) 아직 지원되지 않아요
Entri terenkripsi: isi opsi Password (cari dengan Pencari Kunci dari .exe game) | 暗号化エントリです。パスワードオプションを入力してください (キー検索でゲームの.exeから取得できます) | 条目已加密：请填写密码选项（可用密钥查找器从游戏的 .exe 中获取） | 암호화된 항목이에요. 비밀번호 옵션을 입력하세요 (키 찾기로 게임의 .exe에서 찾을 수 있어요)
Checksum tidak cocok untuk {0} — password kemungkinan salah | {0} のチェックサムが一致しません。パスワードが間違っている可能性があります | {0} 的校验和不匹配，密码可能有误 | {0}의 체크섬이 일치하지 않아요. 비밀번호가 틀렸을 수 있어요
Dekompresi ERISA berakhir lebih awal: {0} | ERISAの展開が途中で終了しました: {0} | ERISA 解压提前结束：{0} | ERISA 압축 해제가 일찍 끝났어요: {0}
ERISA-Archive file | ERISA-Archive file | ERISA-Archive file | ERISA-Archive file
Index PFS tidak valid | PFSのインデックスが無効です | PFS 索引无效 | PFS 인덱스가 올바르지 않아요
Jumlah entri pf2 tidak valid | pf2のエントリ数が無効です | pf2 条目数量无效 | pf2 항목 수가 올바르지 않아요
Index pf2 terpotong | pf2のインデックスが途中で切れています | pf2 索引被截断 | pf2 인덱스가 잘려 있어요
Archive version | アーカイブのバージョン | 压缩包版本 | 아카이브 버전
Versi arsip | アーカイブのバージョン | 压缩包版本 | 아카이브 버전
Auto (pf8, most common) | 自動 (pf8、最も一般的) | 自动（pf8，最常见） | 자동 (pf8, 가장 일반적)
Auto (pf8, paling umum) | 自動 (pf8、最も一般的) | 自动（pf8，最常见） | 자동 (pf8, 가장 일반적)
pf8 (encrypted, newer Artemis) | pf8 (暗号化、新しいArtemis) | pf8（加密，较新的 Artemis） | pf8 (암호화, 최신 Artemis)
pf8 (terenkripsi, Artemis baru) | pf8 (暗号化、新しいArtemis) | pf8（加密，较新的 Artemis） | pf8 (암호화, 최신 Artemis)
pf2 (old, plain) | pf2 (旧形式、暗号化なし) | pf2（旧版，未加密） | pf2 (구형, 암호화 없음)
pf2 (lama, polos) | pf2 (旧形式、暗号化なし) | pf2（旧版，未加密） | pf2 (구형, 암호화 없음)
Bukan arsip QLIE | QLIEアーカイブではありません | 不是 QLIE 压缩包 | QLIE 아카이브가 아니에요
Index QLIE tidak valid | QLIEのインデックスが無効です | QLIE 索引无效 | QLIE 인덱스가 올바르지 않아요
Index terpotong | インデックスが途中で切れています | 索引被截断 | 인덱스가 잘려 있어요
Panjang nama tidak valid | 名前の長さが無効です | 名称长度无效 | 이름 길이가 올바르지 않아요
Nama QLIE tidak terbaca | QLIEの名前を読み取れません | 无法读取 QLIE 名称 | QLIE 이름을 읽을 수 없어요
Entri QLIE di luar arsip | QLIEのエントリがアーカイブの範囲外です | QLIE 条目超出压缩包范围 | QLIE 항목이 아카이브 범위를 벗어났어요
Index QLIE tidak pas | QLIEのインデックスが合いません | QLIE 索引不匹配 | QLIE 인덱스가 맞지 않아요
File terkompresi/terenkripsi QLIE (butuh kunci game, belum didukung) | QLIEの圧縮/暗号化ファイルです (ゲームのキーが必要で、未対応です) | QLIE 压缩/加密文件（需要游戏密钥，尚不支持） | QLIE 압축/암호화 파일이에요 (게임 키가 필요하며 아직 지원되지 않아요)
Pack QLIE belum didukung | QLIEのパックは未対応です | 尚不支持打包 QLIE | QLIE 묶기는 아직 지원되지 않아요
Arsip RGSSAD rusak | RGSSADアーカイブが破損しています | RGSSAD 压缩包已损坏 | RGSSAD 아카이브가 손상됐어요
File terlalu besar: {0} | ファイルが大きすぎます: {0} | 文件过大：{0} | 파일이 너무 커요: {0}
RGSS3A (VX Ace) | RGSS3A (VX Ace) | RGSS3A (VX Ace) | RGSS3A (VX Ace)
Arsip RGSS3A rusak | RGSS3Aアーカイブが破損しています | RGSS3A 压缩包已损坏 | RGSS3A 아카이브가 손상됐어요
Terlalu banyak file | ファイルが多すぎます | 文件过多 | 파일이 너무 많아요
Arsip melebihi 2 GB | アーカイブが2 GBを超えています | 压缩包超过 2 GB | 아카이브가 2 GB를 초과해요
Header RPA tidak valid | RPAのヘッダーが無効です | RPA 头部无效 | RPA 헤더가 올바르지 않아요
Versi tidak didukung: {0} | 未対応のバージョンです: {0} | 不支持的版本：{0} | 지원되지 않는 버전이에요: {0}
Index RPA bukan dict | RPAのインデックスがdictではありません | RPA 索引不是 dict | RPA 인덱스가 dict가 아니에요
RPA version | RPAバージョン | RPA 版本 | RPA 버전
Versi RPA | RPAバージョン | RPA 版本 | RPA 버전
RPA-3.0 (Ren'Py 6.x - 8.x, recommended) | RPA-3.0 (Ren'Py 6.x - 8.x、推奨) | RPA-3.0（Ren'Py 6.x - 8.x，推荐） | RPA-3.0 (Ren'Py 6.x - 8.x, 권장)
RPA-3.0 (Ren'Py 6.x - 8.x, disarankan) | RPA-3.0 (Ren'Py 6.x - 8.x、推奨) | RPA-3.0（Ren'Py 6.x - 8.x，推荐） | RPA-3.0 (Ren'Py 6.x - 8.x, 권장)
RPA-2.0 (old Ren'Py 6.x) | RPA-2.0 (旧Ren'Py 6.x) | RPA-2.0（旧版 Ren'Py 6.x） | RPA-2.0 (구형 Ren'Py 6.x)
RPA-2.0 (Ren'Py 6.x lama) | RPA-2.0 (旧Ren'Py 6.x) | RPA-2.0（旧版 Ren'Py 6.x） | RPA-2.0 (구형 Ren'Py 6.x)
Choose RPA-3.0 if you are not sure. | よくわからない場合はRPA-3.0を選んでください。 | 不确定时请选择 RPA-3.0。 | 잘 모르겠다면 RPA-3.0을 선택하세요.
Pilih RPA-3.0 jika tidak mengetahuinya. | よくわからない場合はRPA-3.0を選んでください。 | 不确定时请选择 RPA-3.0。 | 잘 모르겠다면 RPA-3.0을 선택하세요.
XOR key (hex, optional) | XORキー (hex、任意) | XOR 密钥（hex，可选） | XOR 키 (hex, 선택)
Kunci XOR (hex, opsional) | XORキー (hex、任意) | XOR 密钥（hex，可选） | XOR 키 (hex, 선택)
Up to 8 hex digits (Ren'Py default: DEADBEEF). Only used by RPA-3.0. | 最大8桁のhex (Ren'Pyの既定値: DEADBEEF)。RPA-3.0のみで使用されます。 | 最多 8 位 hex（Ren'Py 默认值：DEADBEEF）。仅用于 RPA-3.0。 | 최대 8자리 hex (Ren'Py 기본값: DEADBEEF). RPA-3.0에서만 사용돼요.
Maks 8 digit hex (bawaan Ren'Py: DEADBEEF). Hanya untuk RPA-3.0. | 最大8桁のhex (Ren'Pyの既定値: DEADBEEF)。RPA-3.0のみで使用されます。 | 最多 8 位 hex（Ren'Py 默认值：DEADBEEF）。仅用于 RPA-3.0。 | 최대 8자리 hex (Ren'Py 기본값: DEADBEEF). RPA-3.0에서만 사용돼요.
Exe key (only if the game needs it) | exeキー (ゲームが必要とする場合のみ) | exe 密钥（仅在游戏需要时） | exe 키 (게임에서 필요한 경우에만)
Kunci exe (hanya jika game memerlukannya) | exeキー (ゲームが必要とする場合のみ) | exe 密钥（仅在游戏需要时） | exe 키 (게임에서 필요한 경우에만)
Exe key (only if the game needs it). Leave empty: for Scene.pck the key is found automatically. Gameexe.dat needs the key if it is encrypted (use Key Finder): 16 hex bytes (e.g. 0x12, 0x34, … or 32 hex digits) or the 暗号 text. | exeキー (ゲームが必要とする場合のみ)。空欄のままにしてください: Scene.pckではキーが自動的に検出されます。Gameexe.datが暗号化されている場合はキーが必要です (キー検索を使用)。16バイトのhex (例: 0x12, 0x34, … または32桁のhex) または暗号テキストを入力します。 | exe 密钥（仅在游戏需要时）。请留空：Scene.pck 的密钥会自动查找。若 Gameexe.dat 已加密则需要密钥（使用密钥查找器）：16 个 hex 字节（例如 0x12, 0x34, … 或 32 位 hex）或 暗号 文本。 | exe 키 (게임에서 필요한 경우에만). 비워 두세요: Scene.pck는 키를 자동으로 찾아요. Gameexe.dat가 암호화되어 있으면 키가 필요해요 (키 찾기 사용): 16바이트 hex (예: 0x12, 0x34, … 또는 32자리 hex) 또는 暗号 텍스트.
Kunci exe (hanya jika game memerlukannya). Kosongkan: untuk Scene.pck kunci dicari otomatis. Gameexe.dat yang terenkripsi butuh kunci (cari dengan Pencari Kunci): 16 byte hex (mis. 0x12, 0x34, … atau 32 digit hex) atau teks 暗号. | exeキー (ゲームが必要とする場合のみ)。空欄のままにしてください: Scene.pckではキーが自動的に検出されます。Gameexe.datが暗号化されている場合はキーが必要です (キー検索を使用)。16バイトのhex (例: 0x12, 0x34, … または32桁のhex) または暗号テキストを入力します。 | exe 密钥（仅在游戏需要时）。请留空：Scene.pck 的密钥会自动查找。若 Gameexe.dat 已加密则需要密钥（使用密钥查找器）：16 个 hex 字节（例如 0x12, 0x34, … 或 32 位 hex）或 暗号 文本。 | exe 키 (게임에서 필요한 경우에만). 비워 두세요: Scene.pck는 키를 자동으로 찾아요. Gameexe.dat가 암호화되어 있으면 키가 필요해요 (키 찾기 사용): 16바이트 hex (예: 0x12, 0x34, … 또는 32자리 hex) 또는 暗号 텍스트.
Kunci tidak valid | キーが無効です | 密钥无效 | 키가 올바르지 않아요
Daftar nama scene tidak valid | シーン名リストが無効です | 场景名称列表无效 | 씬 이름 목록이 올바르지 않아요
Data scene di luar arsip | シーンデータがアーカイブの範囲外です | 场景数据超出压缩包范围 | 씬 데이터가 아카이브 범위를 벗어났어요
File {0} tidak ditemukan di folder. Bongkar Scene.pck asli dulu, lalu edit isi folder hasilnya. | フォルダに {0} が見つかりません。まず元のScene.pckを展開し、出力されたフォルダの内容を編集してください。 | 文件夹中未找到 {0}。请先解包原始 Scene.pck，再编辑生成的文件夹内容。 | 폴더에서 {0}을(를) 찾을 수 없어요. 먼저 원본 Scene.pck를 푼 다음, 생성된 폴더의 내용을 편집하세요.
{0} tidak valid | {0} が無効です | {0} 无效 | {0}이(가) 올바르지 않아요
Scene.pck ini memakai kunci exe, tetapi {0} tidak memuat kunci. Isi opsi Kunci (hex 16 byte) — cari dengan Pencari Kunci. | このScene.pckはexeキーを使用していますが、{0} にキーが含まれていません。キーオプション (16バイトのhex) を入力してください。キー検索で探せます。 | 此 Scene.pck 使用 exe 密钥，但 {0} 中不含密钥。请填写密钥选项（16 字节 hex），可用密钥查找器查找。 | 이 Scene.pck는 exe 키를 사용하지만 {0}에 키가 없어요. 키 옵션(16바이트 hex)을 입력하세요. 키 찾기로 찾을 수 있어요.
Scene "{0}.dat" tidak ada di folder | フォルダにシーン「{0}.dat」がありません | 文件夹中没有场景“{0}.dat” | 폴더에 씬 "{0}.dat"가 없어요
Ukuran Scene.pck melebihi 2 GB | Scene.pckのサイズが2 GBを超えています | Scene.pck 大小超过 2 GB | Scene.pck 크기가 2 GB를 초과해요
Gameexe.dat ini terenkripsi dengan kunci exe. Isi opsi Kunci; cari dengan Pencari Kunci (di folder game yang punya Scene.pck). | このGameexe.datはexeキーで暗号化されています。キーオプションを入力してください。キー検索で探せます (Scene.pckがあるゲームのフォルダで)。 | 此 Gameexe.dat 已用 exe 密钥加密。请填写密钥选项，可用密钥查找器查找（在含有 Scene.pck 的游戏文件夹中）。 | 이 Gameexe.dat는 exe 키로 암호화되어 있어요. 키 옵션을 입력하세요. 키 찾기로 찾을 수 있어요 (Scene.pck가 있는 게임 폴더에서).
Kunci exe salah atau Gameexe.dat rusak | exeキーが間違っているか、Gameexe.datが破損しています | exe 密钥错误或 Gameexe.dat 已损坏 | exe 키가 틀렸거나 Gameexe.dat가 손상됐어요
Gameexe.dat tidak valid | Gameexe.datが無効です | Gameexe.dat 无效 | Gameexe.dat가 올바르지 않아요
Gameexe.ini tidak ditemukan di folder | フォルダにGameexe.iniが見つかりません | 文件夹中未找到 Gameexe.ini | 폴더에서 Gameexe.ini를 찾을 수 없어요
OVK (SiglusEngine voice) | OVK (SiglusEngineのボイス) | OVK（SiglusEngine 语音） | OVK (SiglusEngine 음성)
Tabel OVK tidak valid | OVKのテーブルが無効です | OVK 表无效 | OVK 테이블이 올바르지 않아요
Entri OVK di luar arsip | OVKのエントリがアーカイブの範囲外です | OVK 条目超出压缩包范围 | OVK 항목이 아카이브 범위를 벗어났어요
Entri OVK bukan OGG | OVKのエントリがOGGではありません | OVK 条目不是 OGG | OVK 항목이 OGG가 아니에요
Tidak ada file .ogg di folder | フォルダに.oggファイルがありません | 文件夹中没有 .ogg 文件 | 폴더에 .ogg 파일이 없어요
Ukuran OVK melebihi 2 GB | OVKのサイズが2 GBを超えています | OVK 大小超过 2 GB | OVK 크기가 2 GB를 초과해요
ARC (Silky Engine) | ARC (Silky Engine) | ARC（Silky Engine） | ARC (Silky Engine)
Index ARC (Silky) tidak valid | ARC (Silky) のインデックスが無効です | ARC（Silky）索引无效 | ARC(Silky) 인덱스가 올바르지 않아요
Entri ARC (Silky) tidak valid | ARC (Silky) のエントリが無効です | ARC（Silky）条目无效 | ARC(Silky) 항목이 올바르지 않아요
Choose 32 if you are not sure. | よくわからない場合は32を選んでください。 | 不确定时请选择 32。 | 잘 모르겠다면 32를 선택하세요.
Pilih 32 jika tidak mengetahuinya. | よくわからない場合は32を選んでください。 | 不确定时请选择 32。 | 잘 모르겠다면 32를 선택하세요.
Name XOR key 0-255 (0 = none) | 名前のXORキー 0-255 (0 = なし) | 名称 XOR 密钥 0-255（0 = 无） | 이름 XOR 키 0-255 (0 = 없음)
"""

    const val T13 = """
Kunci XOR nama 0-255 (0 = tanpa) | 名前のXORキー 0-255 (0 = なし) | 名称 XOR 密钥 0-255（0 = 无） | 이름 XOR 키 0-255 (0 = 없음)
Same key the original game uses. 0 for most. | 元のゲームと同じキーを指定します。ほとんどの場合は0です。 | 与原游戏使用相同的密钥。大多数情况为 0。 | 원본 게임과 같은 키를 쓰세요. 대부분 0이에요.
Samakan dengan kunci game asli. 0 untuk kebanyakan. | 元のゲームと同じキーを指定します。ほとんどの場合は0です。 | 与原游戏使用相同的密钥。大多数情况为 0。 | 원본 게임과 같은 키를 쓰세요. 대부분 0이에요.
PAC (Softpal ADV System) | PAC (Softpal ADV System) | PAC（Softpal ADV System） | PAC (Softpal ADV System)
Index PAC tidak valid | PACのインデックスが無効です | PAC 索引无效 | PAC 인덱스가 올바르지 않아요
File PAC terlalu kecil | PACファイルが小さすぎます | PAC 文件过小 | PAC 파일이 너무 작아요
Jumlah entri PAC tidak valid | PACのエントリ数が無効です | PAC 条目数量无效 | PAC 항목 수가 올바르지 않아요
Index PAC di luar arsip | PACのインデックスがアーカイブの範囲外です | PAC 索引超出压缩包范围 | PAC 인덱스가 아카이브 범위를 벗어났어요
Layout PAC tidak cocok | PACのレイアウトが一致しません | PAC 布局不匹配 | PAC 레이아웃이 일치하지 않아요
Entri PAC di luar arsip: {0} | PACのエントリがアーカイブの範囲外です: {0} | PAC 条目超出压缩包范围：{0} | PAC 항목이 아카이브 범위를 벗어났어요: {0}
PAC variant | PACバリアント | PAC 变体 | PAC 변형
Varian PAC | PACバリアント | PAC 变体 | PAC 변형
Classic Softpal (no magic) | 従来型Softpal (マジックなし) | 经典 Softpal（无魔数） | 클래식 Softpal (매직 없음)
Softpal klasik (tanpa magic) | 従来型Softpal (マジックなし) | 经典 Softpal（无魔数） | 클래식 Softpal (매직 없음)
Amuse Craft ("PAC " magic) | Amuse Craft (マジック "PAC ") | Amuse Craft（魔数 "PAC "） | Amuse Craft (매직 "PAC ")
Amuse Craft (magic "PAC ") | Amuse Craft (マジック "PAC ") | Amuse Craft（魔数 "PAC "） | Amuse Craft (매직 "PAC ")
Choose Classic if you are not sure. | よくわからない場合は従来型を選んでください。 | 不确定时请选择经典。 | 잘 모르겠다면 클래식을 선택하세요.
Pilih Klasik jika tidak mengetahuinya. | よくわからない場合は従来型を選んでください。 | 不确定时请选择经典。 | 잘 모르겠다면 클래식을 선택하세요.
File ZIP terlalu kecil | ZIPファイルが小さすぎます | ZIP 文件过小 | ZIP 파일이 너무 작아요
Akhir direktori ZIP tidak ditemukan | ZIPのディレクトリ終端が見つかりません | 未找到 ZIP 目录结尾 | ZIP 디렉터리 끝을 찾을 수 없어요
ZIP64 belum didukung | ZIP64は未対応です | 尚不支持 ZIP64 | ZIP64는 아직 지원되지 않아요
Direktori ZIP tidak valid | ZIPのディレクトリが無効です | ZIP 目录无效 | ZIP 디렉터리가 올바르지 않아요
Entri ZIP rusak | ZIPのエントリが破損しています | ZIP 条目已损坏 | ZIP 항목이 손상됐어요
ZIP terenkripsi belum didukung: {0} | 暗号化ZIPは未対応です: {0} | 尚不支持加密 ZIP：{0} | 암호화된 ZIP은 아직 지원되지 않아요: {0}
Metode kompresi {0} belum didukung: {1} | 圧縮メソッド {0} は未対応です: {1} | 尚不支持压缩方法 {0}：{1} | 압축 방식 {0}은(는) 아직 지원되지 않아요: {1}
Header lokal ZIP rusak | ZIPのローカルヘッダーが破損しています | ZIP 本地头已损坏 | ZIP 로컬 헤더가 손상됐어요
Data deflate tidak valid | deflateデータが無効です | deflate 数据无效 | deflate 데이터가 올바르지 않아요
Compression level | 圧縮レベル | 压缩级别 | 압축 수준
Level kompresi | 圧縮レベル | 压缩级别 | 압축 수준
Fast (bigger file) | 高速 (ファイル大) | 快速（文件较大） | 빠름 (파일 큼)
Cepat (file lebih besar) | 高速 (ファイル大) | 快速（文件较大） | 빠름 (파일 큼)
Terbaik (lebih lambat) | 最高 (低速) | 最佳（较慢） | 최상 (느림)
Index ARC tidak valid | ARCのインデックスが無効です | ARC 索引无效 | ARC 인덱스가 올바르지 않아요
Header ARC tidak valid | ARCのヘッダーが無効です | ARC 头部无效 | ARC 헤더가 올바르지 않아요
Ekstensi tidak valid | 無効な拡張子です | 扩展名无效 | 확장자가 올바르지 않아요
Tabel ARC di luar arsip | ARCのテーブルがアーカイブの範囲外です | ARC 表超出压缩包范围 | ARC 테이블이 아카이브 범위를 벗어났어요
Entri ARC tidak valid | ARCのエントリが無効です | ARC 条目无效 | ARC 항목이 올바르지 않아요
Auto (by longest name) | 自動 (最も長い名前に合わせる) | 自动（按最长名称） | 자동 (가장 긴 이름 기준)
Auto (sesuai nama terpanjang) | 自動 (最も長い名前に合わせる) | 自动（按最长名称） | 자동 (가장 긴 이름 기준)
Choose Auto if you are not sure. | よくわからない場合は自動を選んでください。 | 不确定时请选择自动。 | 잘 모르겠다면 자동을 선택하세요.
Pilih Auto jika tidak mengetahuinya. | よくわからない場合は自動を選んでください。 | 不确定时请选择自动。 | 잘 모르겠다면 자동을 선택하세요.
Ekstensi tidak didukung: {0} | 未対応の拡張子です: {0} | 不支持的扩展名：{0} | 지원되지 않는 확장자예요: {0}
Nama file terlalu panjang (maks 12 byte tanpa ekstensi) | ファイル名が長すぎます (拡張子を除いて最大12バイト) | 文件名过长（不含扩展名最多 12 字节） | 파일 이름이 너무 길어요 (확장자 제외 최대 12바이트)
Nama file terlalu panjang untuk 8 byte (maks 8 byte tanpa ekstensi) | ファイル名が8バイトには長すぎます (拡張子を除いて最大8バイト) | 文件名超出 8 字节限制（不含扩展名最多 8 字节） | 파일 이름이 8바이트로는 너무 길어요 (확장자 제외 최대 8바이트)
Terlalu banyak jenis ekstensi | 拡張子の種類が多すぎます | 扩展名种类过多 | 확장자 종류가 너무 많아요
Offset index XP3 tidak valid | XP3のインデックスオフセットが無効です | XP3 索引偏移量无效 | XP3 인덱스 오프셋이 올바르지 않아요
Flag index XP3 tidak didukung: {0} | XP3のインデックスフラグは未対応です: {0} | 尚不支持 XP3 索引标志：{0} | XP3 인덱스 플래그는 아직 지원되지 않아요: {0}
Segmen XP3 terlalu besar | XP3のセグメントが大きすぎます | XP3 分段过大 | XP3 세그먼트가 너무 커요
Kunci XOR 0-255 (opsional) | XORキー 0-255 (任意) | XOR 密钥 0-255（可选） | XOR 키 0-255 (선택)
Leave empty for no encryption. Must match the key the game expects. | 暗号化しない場合は空欄にしてください。ゲームが想定するキーと一致させる必要があります。 | 不加密时请留空。必须与游戏所需的密钥一致。 | 암호화하지 않으면 비워 두세요. 게임에서 기대하는 키와 같아야 해요.
Kosongkan bila tidak terenkripsi. Harus sama dengan kunci yang dipakai game. | 暗号化しない場合は空欄にしてください。ゲームが想定するキーと一致させる必要があります。 | 不加密时请留空。必须与游戏所需的密钥一致。 | 암호화하지 않으면 비워 두세요. 게임에서 기대하는 키와 같아야 해요.
Header YPF tidak valid | YPFのヘッダーが無効です | YPF 头部无效 | YPF 헤더가 올바르지 않아요
Index YPF tidak valid | YPFのインデックスが無効です | YPF 索引无效 | YPF 인덱스가 올바르지 않아요
Nama YPF tidak terbaca | YPFの名前を読み取れません | 无法读取 YPF 名称 | YPF 이름을 읽을 수 없어요
Pack YPF belum didukung | YPFのパックは未対応です | 尚不支持打包 YPF | YPF 묶기는 아직 지원되지 않아요
Thumbs.db, .DS_Store, desktop.ini | Thumbs.db, .DS_Store, desktop.ini | Thumbs.db, .DS_Store, desktop.ini | Thumbs.db, .DS_Store, desktop.ini
Root folder tidak ada | ルートフォルダがありません | 没有根文件夹 | 루트 폴더가 없어요
Gagal membuat folder {0} | フォルダ {0} を作成できませんでした | 创建文件夹 {0} 失败 | 폴더 {0}을(를) 만들지 못했어요
Nama file kosong | ファイル名が空です | 文件名为空 | 파일 이름이 비어 있어요
Gagal membuat file {0} | ファイル {0} を作成できませんでした | 创建文件 {0} 失败 | 파일 {0}을(를) 만들지 못했어요
Gagal membuka {0} | {0} を開けませんでした | 无法打开 {0} | {0}을(를) 열지 못했어요
FuruArc log | FuruArcログ | FuruArc 日志 | FuruArc 로그
Lihat detail (?) | 詳細を見る (?) | 查看详情 (?) | 자세히 보기 (?)
See details (?) | 詳細を見る (?) | 查看详情 (?) | 자세히 보기 (?)
Pergi ke halaman | ページへ移動 | 转到页面 | 페이지로 이동
BGI / Ethornell | BGI / Ethornell | BGI / Ethornell | BGI / Ethornell
Tyrano Script | Tyrano Script | Tyrano Script | Tyrano Script
Silky Engine | Silky Engine | Silky Engine | Silky Engine
Siglus Engine (Gameexe.dat) | Siglus Engine (Gameexe.dat) | Siglus Engine (Gameexe.dat) | Siglus Engine (Gameexe.dat)
Siglus Engine (Voice OVK) | Siglus Engine (Voice OVK) | Siglus Engine (Voice OVK) | Siglus Engine (Voice OVK)
Voice OVK | Voice OVK | Voice OVK | Voice OVK
Yaneurao Itufuru | Yaneurao Itufuru | Yaneurao Itufuru | Yaneurao Itufuru
Adv32 (Circus) DAT | Adv32 (Circus) DAT | Adv32 (Circus) DAT | Adv32 (Circus) DAT
Adv32 (Circus) CRM | Adv32 (Circus) CRM | Adv32 (Circus) CRM | Adv32 (Circus) CRM
RPGM MV | RPGM MV | RPGM MV | RPGM MV
RPGM MZ | RPGM MZ | RPGM MZ | RPGM MZ
RPGM XP | RPGM XP | RPGM XP | RPGM XP
RPGM VX | RPGM VX | RPGM VX | RPGM VX
RPGM VX ACE | RPGM VX ACE | RPGM VX ACE | RPGM VX ACE
GBK (Mandarin sederhana) | GBK (簡体字中国語) | GBK（简体中文） | GBK (중국어 간체)
Big5 (Mandarin tradisional) | Big5 (繁体字中国語) | Big5（繁体中文） | Big5 (중국어 번체)
txt, ks, tjs, ini, csv, srt, ass, lrc, log | txt, ks, tjs, ini, csv, srt, ass, lrc, log | txt, ks, tjs, ini, csv, srt, ass, lrc, log | txt, ks, tjs, ini, csv, srt, ass, lrc, log
JSON VNTP | JSON VNTP | JSON VNTP | JSON VNTP
Manage the Game List | ゲームリストの管理 | 管理游戏列表 | 게임 목록 관리
Tap the settings icon (two sliders) on the main Game Assets screen to open the list order and three tools: find covers online, add a main folder (every subfolder inside is added as a game at once; ones already listed are skipped), and delete the whole list (only the list; the real folders and files are safe). | ゲームアセットのメイン画面で設定アイコン（2本のスライダー）をタップすると、リストの並び順と3つのツールが開きます：カバーをオンラインで探す、メインフォルダを追加（中のサブフォルダがすべて一度にゲームとして追加され、すでにあるものはスキップ）、リスト全体を削除（リストのみで、実際のフォルダとファイルは安全です）。 | 在游戏资源主界面点击设置图标（两个滑块）可打开列表排序和三个工具：在线查找封面、添加主文件夹（其中所有子文件夹一次性作为游戏添加，已在列表中的会跳过）、删除整个列表（仅删除列表，实际的文件夹和文件不受影响）。 | 게임 에셋 메인 화면에서 설정 아이콘(슬라이더 두 개)을 누르면 목록 정렬과 세 가지 도구가 열립니다: 온라인 커버 찾기, 메인 폴더 추가(안의 모든 하위 폴더가 한 번에 게임으로 추가되며 이미 있는 것은 건너뜀), 목록 전체 삭제(목록만 삭제되며 실제 폴더와 파일은 안전합니다).
"""

    val ALL = listOf(T7, T8, T9, T10, T11, T12, T13)
}
