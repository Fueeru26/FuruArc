package com.furuarc.i18n.data

/** Translation data for JA/ZH/KO, part 4 (English | Japanese | Chinese | Korean). Split so each constant stays under 64 KB. */
internal object TrDataPart4 {
    const val T20 = """
Script type is detected per file: .rpy (Ren'Py), .ks (Kirikiri/Tyrano), .s (QLIE), .cst (CatSystem 2), .dat (SiglusEngine) and .txt/.ast (NScripter/Artemis). "Auto" encoding fits most files. | スクリプトの種類はファイルごとに判別されます: .rpy（Ren'Py）、.ks（Kirikiri/Tyrano）、.s（QLIE）、.cst（CatSystem 2）、.dat（SiglusEngine）、.txt/.ast（NScripter/Artemis）。ほとんどのファイルでは「自動」のエンコードが適しています。 | 脚本类型按文件分别识别：.rpy (Ren'Py)、.ks (Kirikiri/Tyrano)、.s (QLIE)、.cst (CatSystem 2)、.dat (SiglusEngine) 以及 .txt/.ast (NScripter/Artemis)。“自动”编码适用于大多数文件。 | 스크립트 유형은 파일마다 판별해요: .rpy(Ren'Py), .ks(Kirikiri/Tyrano), .s(QLIE), .cst(CatSystem 2), .dat(SiglusEngine), .txt/.ast(NScripter/Artemis). 대부분의 파일에는 ‘자동’ 인코딩이 맞아요.
Output keeps the folder structure (script.rpyc → script.rpy). Screens are not decompiled yet and are written as comments. | 出力はフォルダ構造を維持します（script.rpyc → script.rpy）。スクリーンはまだデコンパイルされず、コメントとして書き出されます。 | 输出会保留文件夹结构（script.rpyc → script.rpy）。界面 (screen) 暂不支持反编译，会写成注释。 | 출력은 폴더 구조를 유지해요(script.rpyc → script.rpy). 스크린은 아직 디컴파일하지 않고 주석으로 기록돼요.
".ks" scripts: each text line (inline tags such as [r] [p] included) becomes one entry; do not change or remove tags. ".scn" (PSB) scripts: speaker names, messages and choices; newline = real newline. If the file already has an extra language slot, the translation goes to the last slot; otherwise the original text is overwritten. | ".ks" スクリプト: 各テキスト行（[r] [p] などのインラインタグを含む）が1つのエントリになります。タグは変更・削除しないでください。".scn"（PSB）スクリプト: 話者名、メッセージ、選択肢。改行は実際の改行です。ファイルにすでに追加の言語スロットがある場合、翻訳は最後のスロットに入り、ない場合は元のテキストが上書きされます。 | “.ks”脚本：每一行文本（包括 [r] [p] 等行内标签）成为一个条目，请勿修改或删除标签。“.scn” (PSB) 脚本：包含说话人名称、消息和选项，换行即真实换行。如果文件已有额外的语言槽位，译文会写入最后一个槽位；否则会覆盖原文。 | ".ks" 스크립트: 각 텍스트 줄([r] [p] 같은 인라인 태그 포함)이 항목 하나가 돼요. 태그는 바꾸거나 지우지 마세요. ".scn"(PSB) 스크립트: 화자 이름, 메시지, 선택지가 대상이며 줄바꿈은 실제 줄바꿈이에요. 파일에 이미 추가 언어 슬롯이 있으면 번역이 마지막 슬롯에 들어가고, 없으면 원문을 덮어써요.
Text lines, speaker names (#name) and [glink] button texts are collected. Do not change or remove tags. | テキスト行、話者名（#name）、[glink] ボタンのテキストが収集されます。タグは変更・削除しないでください。 | 会收集文本行、说话人名称 (#name) 和 [glink] 按钮文本。请勿修改或删除标签。 | 텍스트 줄, 화자 이름(#name), [glink] 버튼 텍스트를 수집해요. 태그는 바꾸거나 지우지 마세요.
Text lines and select choices are taken from the decoded 0.txt. Pick the encoding that matches the game. | テキスト行と select の選択肢は、デコードされた 0.txt から取得されます。ゲームに合ったエンコードを選んでください。 | 文本行和 select 选项取自解码后的 0.txt。请选择与游戏匹配的编码。 | 텍스트 줄과 select 선택지는 디코딩된 0.txt에서 가져와요. 게임에 맞는 인코딩을 고르세요.
Dialogue lines ([n] = line break, keep it) and ^select choices are taken from text .s scripts. Pick the encoding that matches the game. | セリフ行（[n] = 改行。そのまま残してください）と ^select の選択肢がテキスト形式の .s スクリプトから取得されます。ゲームに合ったエンコードを選んでください。 | 对话行（[n] = 换行，请保留）和 ^select 选项取自文本格式的 .s 脚本。请选择与游戏匹配的编码。 | 대사 줄([n] = 줄바꿈, 그대로 두세요)과 ^select 선택지는 텍스트형 .s 스크립트에서 가져와요. 게임에 맞는 인코딩을 고르세요.
All dialogue/narration lines of Artemis .txt files are collected (# names, * labels, [tags] and // comments skipped). Pick the encoding that matches the game. .ast files: dialogue, choices, speaker names and ruby text are collected; tags and file names stay untouched. | Artemis .txt ファイルのすべてのセリフ/地の文が収集されます（# 名前、* ラベル、[タグ]、// コメントはスキップ）。ゲームに合ったエンコードを選んでください。.ast ファイル: セリフ、選択肢、話者名、ルビテキストが収集され、タグとファイル名はそのままです。 | 会收集 Artemis .txt 文件中的所有对话/旁白行（跳过 # 名称、* 标签、[标签] 和 // 注释）。请选择与游戏匹配的编码。.ast 文件：会收集对话、选项、说话人名称和注音文本；标签和文件名保持不变。 | Artemis .txt 파일의 모든 대사/지문 줄을 수집해요(# 이름, * 라벨, [태그], // 주석은 건너뜀). 게임에 맞는 인코딩을 고르세요. .ast 파일: 대사, 선택지, 화자 이름, 루비 텍스트를 수집하며 태그와 파일 이름은 그대로 둬요.
Dialogue, speaker names and choice command texts are collected from .cst files. Pick the game's encoding (usually Shift-JIS). | .cst ファイルから、セリフ、話者名、選択肢コマンドのテキストが収集されます。ゲームのエンコードを選んでください（通常は Shift-JIS）。 | 会从 .cst 文件中收集对话、说话人名称和选项命令文本。请选择游戏所用的编码（通常为 Shift-JIS）。 | .cst 파일에서 대사, 화자 이름, 선택지 명령 텍스트를 수집해요. 게임의 인코딩을 고르세요(보통 Shift-JIS).
Dialogue/name/choice texts are collected from SiglusEngine scene .dat files (from an unpacked Scene.pck) by filtering non-ASCII strings, not by bytecode analysis, so a few internal strings may show up. Delete such lines from the export if you do not want them changed. | セリフ/名前/選択肢のテキストは、SiglusEngine のシーン .dat ファイル（展開した Scene.pck のもの）から、バイトコード解析ではなく非 ASCII 文字列のフィルタリングで収集されるため、内部文字列が少し混ざることがあります。変更したくない場合は、そうした行をエクスポートから削除してください。 | 对话/名称/选项文本是从 SiglusEngine 场景 .dat 文件（来自已解包的 Scene.pck）中，通过过滤非 ASCII 字符串收集的，而非字节码分析，因此可能混入少量内部字符串。如果不想修改这些内容，请从导出中删除相应行。 | 대사/이름/선택지 텍스트는 SiglusEngine 장면 .dat 파일(압축을 푼 Scene.pck의 것)에서 바이트코드 분석이 아니라 비ASCII 문자열 필터링으로 수집해요. 그래서 내부 문자열이 일부 섞일 수 있어요. 바꾸고 싶지 않다면 내보낸 목록에서 그런 줄을 지우세요.
All strings from Escu:de binary scripts (ESCR1_00, unpacked .bin files) are collected; internal resource names are filtered. The string table is rewritten with new offsets on import. Use Shift-JIS for original games. | Escu:de バイナリスクリプト（ESCR1_00、展開した .bin ファイル）のすべての文字列が収集され、内部のリソース名は除外されます。インポート時に文字列テーブルは新しいオフセットで書き直されます。オリジナルのゲームでは Shift-JIS を使ってください。 | 会收集 Escu:de 二进制脚本（ESCR1_00、已解包的 .bin 文件）中的所有字符串，并过滤掉内部资源名称。导入时字符串表会以新的偏移量重写。原版游戏请使用 Shift-JIS。 | Escu:de 바이너리 스크립트(ESCR1_00, 압축을 푼 .bin 파일)의 모든 문자열을 수집하고 내부 리소스 이름은 걸러내요. 가져올 때 문자열 테이블은 새 오프셋으로 다시 써요. 원본 게임에는 Shift-JIS를 사용하세요.
pushstring texts of Favorite/FVP .hcb scripts are collected (ASCII resource names skipped). Jump/call addresses are recomputed on import. Texts over 254 bytes are left unchanged. Use Shift-JIS for original games. | Favorite/FVP .hcb スクリプトの pushstring テキストが収集されます（ASCII のリソース名はスキップ）。ジャンプ/コールのアドレスはインポート時に再計算されます。254 バイトを超えるテキストは変更されません。オリジナルのゲームでは Shift-JIS を使ってください。 | 会收集 Favorite/FVP .hcb 脚本中的 pushstring 文本（跳过 ASCII 资源名）。跳转/调用地址会在导入时重新计算。超过 254 字节的文本保持不变。原版游戏请使用 Shift-JIS。 | Favorite/FVP .hcb 스크립트의 pushstring 텍스트를 수집해요(ASCII 리소스 이름은 건너뜀). 점프/호출 주소는 가져올 때 다시 계산해요. 254바이트를 넘는 텍스트는 바꾸지 않아요. 원본 게임에는 Shift-JIS를 사용하세요.
Messages, choices and speaker names of WillPlus/AdvHD .ws2 scripts are collected through a disassembler (encrypted files are detected automatically). The %LC/%LF name prefix and %K%P message suffix are preserved; leave other % codes inside texts untouched. | WillPlus/AdvHD .ws2 スクリプトのメッセージ、選択肢、話者名が、逆アセンブラ経由で収集されます（暗号化されたファイルは自動検出）。%LC/%LF の名前プレフィックスと %K%P のメッセージサフィックスは保持されます。テキスト内のその他の % コードには触れないでください。 | 通过反汇编器收集 WillPlus/AdvHD .ws2 脚本的消息、选项和说话人名称（自动检测加密文件）。%LC/%LF 名称前缀和 %K%P 消息后缀会被保留；文本中的其他 % 代码请勿改动。 | WillPlus/AdvHD .ws2 스크립트의 메시지, 선택지, 화자 이름을 디스어셈블러로 수집해요(암호화된 파일은 자동 감지). %LC/%LF 이름 접두사와 %K%P 메시지 접미사는 그대로 유지돼요. 텍스트 안의 다른 % 코드는 건드리지 마세요.
Messages and speaker names of Silky Engine .mes scripts (Plus and Ai6Win variants detected automatically). Newline = real newline, ruby = [text]; do not nest [ ] or put newlines inside. Addresses are recomputed on import. | Silky Engine .mes スクリプト（Plus と Ai6Win のバリアントは自動検出）のメッセージと話者名です。改行は実際の改行、ルビは [text] です。[ ] を入れ子にしたり、中に改行を入れたりしないでください。アドレスはインポート時に再計算されます。 | Silky Engine .mes 脚本（自动检测 Plus 和 Ai6Win 变体）的消息和说话人名称。换行即真实换行，注音为 [text]；请勿嵌套 [ ] 或在其中放入换行。地址会在导入时重新计算。 | Silky Engine .mes 스크립트(Plus와 Ai6Win 변형은 자동 감지)의 메시지와 화자 이름이에요. 줄바꿈은 실제 줄바꿈이고 루비는 [text]예요. [ ]를 중첩하거나 그 안에 줄바꿈을 넣지 마세요. 주소는 가져올 때 다시 계산해요.
Speaker names and messages of Adv32 (Circus) .mes scripts. Latin letters are converted from full-width to ASCII on export and back to full-width on import (the game font has no half-width letters). Newline = real newline. The header offset table is recomputed on import; characters outside Shift-JIS become ？. | Adv32（Circus）.mes スクリプトの話者名とメッセージです。ラテン文字はエクスポート時に全角から ASCII に変換され、インポート時に全角に戻されます（ゲームのフォントに半角文字がないため）。改行は実際の改行です。ヘッダーのオフセットテーブルはインポート時に再計算され、Shift-JIS にない文字は ？ になります。 | Adv32 (Circus) .mes 脚本的说话人名称和消息。拉丁字母在导出时由全角转换为 ASCII，导入时再转回全角（游戏字体没有半角字母）。换行即真实换行。头部偏移表会在导入时重新计算；Shift-JIS 以外的字符会变成 ？。 | Adv32(Circus) .mes 스크립트의 화자 이름과 메시지예요. 라틴 문자는 내보낼 때 전각에서 ASCII로 바뀌고 가져올 때 다시 전각으로 돌아와요(게임 글꼴에 반각 문자가 없기 때문이에요). 줄바꿈은 실제 줄바꿈이에요. 헤더 오프셋 테이블은 가져올 때 다시 계산하며, Shift-JIS에 없는 문자는 ？로 바뀌어요.
Messages, names and choices of BGI/Ethornell scripts (V0, V1, and BurikoCompiledScriptVer1.00 with header). Scripts in archives are usually DSC-compressed: unpack with the Decode DSC option first. Changed texts are appended to the file end and pointers redirected. Ruby is left unchanged. Old V0 scripts are not auto-detected: use the BGI engine menu. | BGI/Ethornell スクリプト（V0、V1、ヘッダー付きの BurikoCompiledScriptVer1.00）のメッセージ、名前、選択肢です。アーカイブ内のスクリプトは通常 DSC 圧縮されているため、先に「DSC をデコード」オプションで展開してください。変更したテキストはファイル末尾に追加され、ポインタがリダイレクトされます。ルビは変更されません。古い V0 スクリプトは自動検出されないため、BGI エンジンのメニューを使ってください。 | BGI/Ethornell 脚本（V0、V1，以及带头部的 BurikoCompiledScriptVer1.00）的消息、名称和选项。压缩包中的脚本通常经过 DSC 压缩：请先使用“解码 DSC”选项解包。修改后的文本会追加到文件末尾，并重定向指针。注音保持不变。旧版 V0 脚本无法自动识别：请使用 BGI 引擎菜单。 | BGI/Ethornell 스크립트(V0, V1, 헤더가 있는 BurikoCompiledScriptVer1.00)의 메시지, 이름, 선택지예요. 아카이브 안의 스크립트는 보통 DSC로 압축되어 있으니 먼저 ‘DSC 디코드’ 옵션으로 풀어 주세요. 바뀐 텍스트는 파일 끝에 덧붙이고 포인터를 다시 연결해요. 루비는 바꾸지 않아요. 오래된 V0 스크립트는 자동 감지되지 않으니 BGI 엔진 메뉴를 사용하세요.
Yaneurao Itufuru script texts (scanned from text opcodes 0x02 and 0x1E). Lengths are rewritten on import; 0x02 lines must end with a newline (added automatically). Not auto-detected: run via the Itufuru engine menu. | Yaneurao Itufuru スクリプトのテキストです（テキストオペコード 0x02 と 0x1E からスキャン）。長さはインポート時に書き換えられ、0x02 の行は改行で終わる必要があります（自動で追加されます）。自動検出はされないため、Itufuru エンジンのメニューから実行してください。 | Yaneurao Itufuru 脚本的文本（从文本操作码 0x02 和 0x1E 扫描得到）。长度会在导入时重写；0x02 行必须以换行结尾（会自动添加）。不会自动识别：请通过 Itufuru 引擎菜单运行。 | Yaneurao Itufuru 스크립트의 텍스트예요(텍스트 오피코드 0x02와 0x1E에서 스캔). 길이는 가져올 때 다시 쓰며, 0x02 줄은 줄바꿈으로 끝나야 해요(자동으로 추가돼요). 자동 감지되지 않으니 Itufuru 엔진 메뉴로 실행하세요.
Texts (UTF-16) from the conststr section of EntisGLS .csx scripts, version 2.x–3.x; only non-ASCII strings are collected. Scripts come from the NOA archive (script.noa) — Key Finder can find the archive password. CSX 1.x (strings in the image section) is not supported. | EntisGLS .csx スクリプト（バージョン 2.x–3.x）の conststr セクションのテキスト（UTF-16）です。非 ASCII の文字列だけが収集されます。スクリプトは NOA アーカイブ（script.noa）から得られ、キー検出でアーカイブのパスワードを探せます。CSX 1.x（文字列がイメージセクションにある形式）は未対応です。 | EntisGLS .csx 脚本（2.x–3.x 版）conststr 段中的文本 (UTF-16)；只收集非 ASCII 字符串。脚本来自 NOA 压缩包 (script.noa)，可用密钥查找来找出压缩包密码。不支持 CSX 1.x（字符串位于镜像段中）。 | EntisGLS .csx 스크립트(버전 2.x–3.x)의 conststr 섹션 텍스트(UTF-16)예요. 비ASCII 문자열만 수집해요. 스크립트는 NOA 아카이브(script.noa)에서 가져오며, 키 찾기로 아카이브 비밀번호를 찾을 수 있어요. CSX 1.x(문자열이 이미지 섹션에 있는 형식)는 지원하지 않아요.
Shift-JIS texts from the text block of NeXAS .bin scripts (Script.pac); only non-ASCII segments are collected. Import rewrites the text block without recalculating offsets — length is free, but test in the game. | NeXAS .bin スクリプト（Script.pac）のテキストブロックにある Shift-JIS テキストです。非 ASCII のセグメントだけが収集されます。インポートはオフセットを再計算せずにテキストブロックを書き換えます。長さは自由ですが、ゲームで確認してください。 | NeXAS .bin 脚本 (Script.pac) 文本块中的 Shift-JIS 文本；只收集非 ASCII 段。导入时会重写文本块，但不会重新计算偏移量——长度不受限制，但请在游戏中测试。 | NeXAS .bin 스크립트(Script.pac)의 텍스트 블록에 있는 Shift-JIS 텍스트예요. 비ASCII 구간만 수집해요. 가져올 때 오프셋을 다시 계산하지 않고 텍스트 블록을 다시 써요. 길이는 자유지만 게임에서 확인해 보세요.
Entries whose original text changed are skipped. Latin text automatically gets a ` prefix so it is read as text, not a command. | 元のテキストが変更されたエントリはスキップされます。ラテン文字のテキストには、コマンドではなくテキストとして読み込まれるよう、自動的に ` プレフィックスが付きます。 | 原文已更改的条目会被跳过。拉丁文本会自动加上 ` 前缀，以便被当作文本而不是命令读取。 | 원문이 바뀐 항목은 건너뛰어요. 라틴 문자 텍스트에는 명령이 아니라 텍스트로 읽히도록 ` 접두사가 자동으로 붙어요.
Entries whose original text changed are skipped. Output .ks files are UTF-16 (BOM), which Kirikiri supports. | 元のテキストが変更されたエントリはスキップされます。出力される .ks ファイルは UTF-16（BOM）で、Kirikiri が対応しています。 | 原文已更改的条目会被跳过。输出的 .ks 文件为 UTF-16 (BOM)，Kirikiri 支持该编码。 | 원문이 바뀐 항목은 건너뛰어요. 출력되는 .ks 파일은 Kirikiri가 지원하는 UTF-16(BOM)이에요.
Entries whose original text changed since export are skipped. | エクスポート後に元のテキストが変更されたエントリはスキップされます。 | 导出后原文发生更改的条目会被跳过。 | 내보낸 뒤 원문이 바뀐 항목은 건너뛰어요.
VNTP JSON holds only names and dialogue (in order, duplicates kept). It is meant for translators and cannot be imported into the Translation Editor. | VNTP JSON には名前とセリフだけが（順序どおり、重複も含めて）入っています。翻訳者向けであり、翻訳エディターにはインポートできません。 | VNTP JSON 只包含名称和对话（按顺序，保留重复项）。它是为译者准备的，无法导入到翻译编辑器。 | VNTP JSON에는 이름과 대사만(순서대로, 중복 포함) 들어 있어요. 번역가용이며 번역 편집기로는 가져올 수 없어요.
Done: {0} texts replaced in {1} files ({2} entries skipped, original text changed) | 完了: {0} 個のテキストを {1} 個のファイルで置き換えました（{2} 件スキップ。元のテキストが変更されています） | 完成：在 {1} 个文件中替换了 {0} 段文本（跳过 {2} 条，原文已更改） | 완료: 파일 {1}개에서 텍스트 {0}개를 교체했어요({2}개 건너뜀, 원문이 바뀜)
{0} characters | {0} 文字 | {0} 个字符 | {0}자
Extension | 拡張子 | 扩展名 | 확장자
Entropy | エントロピー | 熵 | 엔트로피
Choices (^select) | 選択肢（^select） | 选项 (^select) | 선택지(^select)
Compression | 圧縮 | 压缩 | 압축
entries | 件 | 个条目 | 개 항목
Folder: | フォルダ: | 文件夹： | 폴더:
Files scanned: | スキャンしたファイル: | 已扫描文件： | 스캔한 파일:
Keys found: | 見つかったキー: | 找到的密钥： | 찾은 키:
Status: | 状態: | 状态： | 상태:
Type: | 種類: | 类型： | 유형:
Key: | キー: | 密钥： | 키:
Source: | ソース: | 来源： | 출처:
File: | ファイル: | 文件： | 파일:
Total entries: | 総項目数: | 条目总数： | 전체 항목 수:
Filled: | 入力済み: | 已填写： | 입력됨:
Empty: | 空: | 为空： | 비어 있음:
Same as original: | 原文と同じ: | 与原文相同： | 원문과 동일:
Control codes differ: | 制御コードが異なる: | 控制码不一致： | 제어 코드가 다름:
Lines longer than {0}: | {0} 文字を超える行: | 超过 {0} 个字符的行： | {0}자를 넘는 줄:
Inconsistent (same original, different translation): | 不整合（原文は同じで訳文が異なる）: | 不一致（原文相同但译文不同）： | 불일치(원문은 같은데 번역이 다름):
Duplicate keys (file+path): | 重複キー（ファイル+パス）: | 重复键（文件+路径）： | 중복 키(파일+경로):
Longest line: | 最長行: | 最长行： | 가장 긴 줄:
tilesets | タイルセット | 图块集 | 타일셋
faces | 顔グラフィック | 脸图 | 얼굴 그래픽
@default in the annotation is only the default shown by the RPG Maker editor. The values the game uses live in plugins.js (parameters) or in code defaults (e.g. parameters['x'] || 10); both can be edited in the Plugin Scanner. | 注釈内の @default は、RPGツクールのエディターに表示される既定値にすぎません。ゲームが実際に使う値は plugins.js（parameters）またはコード内の既定値（例: parameters['x'] || 10）にあり、どちらもプラグインスキャナーで編集できます。 | 注解中的 @default 只是 RPG Maker 编辑器中显示的默认值。游戏实际使用的值存放在 plugins.js（parameters）或代码默认值（例如 parameters['x'] || 10）中，二者都可以在插件扫描器中编辑。 | 주석의 @default는 RPG Maker 편집기에 표시되는 기본값일 뿐이에요. 게임이 실제로 쓰는 값은 plugins.js(parameters)나 코드 기본값(예: parameters['x'] || 10)에 있으며, 둘 다 플러그인 스캐너에서 편집할 수 있어요.
Shift-JIS (Japanese) | Shift-JIS（日本語） | Shift-JIS（日语） | Shift-JIS(일본어)
EUC-KR (Korean) | EUC-KR（韓国語） | EUC-KR（韩语） | EUC-KR(한국어)
48 bytes | 48 バイト | 48 字节 | 48바이트
36 bytes | 36 バイト | 36 字节 | 36바이트
Index | インデックス | 索引 | 인덱스
zlib (variant 4) | zlib（バリアント 4） | zlib（变体 4） | zlib(변형 4)
pf6 (plain) | pf6（無暗号） | pf6（未加密） | pf6(평문)
32 bytes (0x20) | 32 バイト (0x20) | 32 字节 (0x20) | 32바이트 (0x20)
30 bytes (0x1E) | 30 バイト (0x1E) | 30 字节 (0x1E) | 30바이트 (0x1E)
20 bytes (0x14) | 20 バイト (0x14) | 20 字节 (0x14) | 20바이트 (0x14)
16 bytes (0x10) | 16 バイト (0x10) | 16 字节 (0x10) | 16바이트 (0x10)
Normal | 標準 | 标准 | 보통
8 bytes | 8 バイト | 8 字节 | 8바이트
12 bytes | 12 バイト | 12 字节 | 12바이트
Healthy | 正常 | 正常 | 정상
Could not read the file: | ファイルを読み込めませんでした: | 无法读取文件： | 파일을 읽을 수 없어요:
Checked: | チェック済み: | 已检查： | 검사함:
Healthy: | 正常: | 正常： | 정상:
Warnings: | 警告: | 警告： | 경고:
Problems: | 問題: | 问题： | 문제:
Skipped (plain image/audio/video): | スキップ（通常の画像/オーディオ/動画）: | 已跳过（普通图片/音频/视频）： | 건너뜀(일반 이미지/오디오/비디오):
Total size: | 合計サイズ: | 总大小： | 총 크기:
Files: | ファイル: | 文件： | 파일:
, folders: | 、フォルダ: | ，文件夹： | , 폴더:
Top extensions: | 上位の拡張子: | 常见扩展名： | 상위 확장자:
files: | 個のファイル: | 个文件： | 개 파일:
Not yet checked: | 未チェック: | 尚未检查： | 아직 검사하지 않음:
files (next batch) | 個のファイル（次のバッチ） | 个文件（下一批） | 개 파일(다음 배치)
Size A | サイズ A | 大小 A | 크기 A
Size B | サイズ B | 大小 B | 크기 B
Added: | 追加: | 新增： | 추가됨:
Changed: | 変更: | 已更改： | 변경됨:
Removed: | 削除: | 已删除： | 삭제됨:
Same: | 同一: | 相同： | 동일:
Mode: | モード: | 模式： | 모드:
Lines A: | A の行数: | A 的行数： | A 줄 수:
Lines B: | B の行数: | B 的行数： | B 줄 수:
Added in B: | B で追加: | B 中新增： | B에서 추가됨:
Removed from A: | A から削除: | A 中已删除： | A에서 삭제됨:
Entries A/B: | 項目数 A/B: | 条目数 A/B： | 항목 수 A/B:
Filled A/B: | 入力済み A/B: | 已填写 A/B： | 입력됨 A/B:
New entries: | 新規項目: | 新条目： | 새 항목:
Removed entries: | 削除された項目: | 已删除的条目： | 삭제된 항목:
Original changed: | 原文が変更: | 原文已更改： | 원문이 변경됨:
Translation changed: | 訳文が変更: | 译文已更改： | 번역이 변경됨:
Created: | 作成日: | 创建时间： | 생성일:
"""

    const val T21 = """
Media Player and "Open with…" | Media Player と「アプリで開く」 | 媒体播放器与“打开方式” | 미디어 플레이어와 “다음으로 열기”
Media Player is on the Support Tools tab with three menus: Image Gallery, Audio Player and Video Player.\n• Audio and Video Player have four buttons at the top: Player, Queue, Folders and Playlists.\n• Folders: tap "Add Folder" and pick a folder; only the folder names are listed (turn on "This folder or subfolders too" to scan subfolders as well). Tap a folder to scan it; its content becomes the Queue. "Add Files" appends single files to the Queue.\n• Queue: a list with cover, title, artist, album and duration, 50 items per page (adjustable). Use the up/down arrows to reorder, and the three-dot button for Song info, Play next, Remove from queue, Add to Favorites, Add to playlist, Share… and Open in File Inspection.\n• Playlists: tap "Add Playlist" to create one. Playlists are shown in 3 columns; the three dots offer Rename and Delete. "Favorites" is always first and cannot be renamed or deleted. Tap a list to load it into the Queue.\n• Player: cover, title, Favorite, Info, add to playlist, repeat, shuffle, speed, A–B loop, sleep timer, Equalizer, and background play with notification controls. The Video Player adds Rotate Screen and Fullscreen buttons, double-tap to skip, and vertical swipes for brightness (left) and volume (right).\n• Image Gallery: Gallery, Folders and Collections buttons. The gallery can be a list or a grid (60 images per page), with a three-dot button for Add to Favorites, Add to collection, etc. Collections work like Playlists.\n• Folders, Playlists/Collections and Favorites are separate for Audio, Video and Images.\n• The Media Settings button holds the player settings plus export and import of the settings together with all lists.\n• In Game Assets, media viewers have a Media Player icon that opens the asset in Media Player.\n• The seek bar jumps straight to the tapped position.\n• Open with…: files from a file manager or the Share/Send to menu can be opened with FuruArc. Media opens in Media Player, text and archive formats in the matching feature, and unknown formats directly in File Inspection. It can be switched off in System settings.\n• Apply to Queue / Gallery: tap Folder, Favorites, Collection or Playlist. If the Queue (or Gallery) is empty it is loaded directly. Otherwise an "Apply to Queue" window offers Load (replace, with a confirmation warning) and Add (append to the current list). The folder three-dot menu has Load into Queue and Add to Queue. Emptying the Queue also empties the Player.\n• Video Player: the Subtitle icon (next to the playlist icon) uploads an SRT, VTT or ASS/SSA subtitle file (UTF-8); it lasts while the app is open.\n• The audio notification is media-style: cover, title, artist, a seek bar with times, and Favorite, Previous, Play/Pause, Next and Close buttons.\n• "Open with…" is temporary: opened media does not overwrite your Gallery, Player and Queue; they come back when you leave the Media Player screen.\n• Search: the magnifier icon left of the select-mode icon (Queue and Gallery) shows or hides the search field. Select mode asks for confirmation before deleting.\n• Folder / Favorites / Collection / Playlist: the three-dot menu has "View content" (a preview with search and pages) and "Empty". "Load into Queue/Gallery" goes straight to the overwrite warning.\n• Media Settings: "Arrange the list" (Drag mode or Up / down arrows), separate Remember last position switches for Audio and Video (off by default), and automatic subtitles & lyrics with a text size option.\n• The last played audio and video with their position are restored (paused) when the app opens again. Leaving and re-entering the video player also continues from the last position without starting to play.\n• Synced lyrics (.lrc) in the Audio Player and subtitles in the Video Player: found automatically by the same file name, can be chosen manually, shifted by ±0.5 s, and resized. Position bookmarks and picture-in-picture are available in the Player.\n• Video fullscreen: swiping from the screen edges (status / navigation area) does not change brightness or volume. | メディアプレーヤーはサポートツールタブにあり、画像ギャラリー、オーディオプレーヤー、ビデオプレーヤーの3つのメニューがあります。\n• オーディオ/ビデオプレーヤーの上部には、プレーヤー、キュー、フォルダー、プレイリストの4つのボタンがあります。\n• フォルダー：「フォルダーを追加」でフォルダーを選ぶと、フォルダー名だけが一覧表示されます（「このフォルダーとサブフォルダー」をオンにするとサブフォルダーもスキャン）。フォルダーをタップするとスキャンされ、その内容がキューになります。「ファイルを追加」は個別のファイルをキューに追加します。\n• キュー：カバー、タイトル、アーティスト、アルバム、長さを表示し、1ページ50件（変更可）。上下の矢印で順序を変更でき、3点ボタンから曲の情報、次に再生、キューから削除、お気に入りに追加、プレイリストに追加、共有…、ファイル検査で開くを選べます。\n• プレイリスト：「プレイリストを追加」で作成します。3列で表示され、3点ボタンから名前の変更と削除ができます。「お気に入り」は常に先頭にあり、名前の変更も削除もできません。リストをタップするとキューに読み込まれます。\n• プレーヤー：カバー、タイトル、お気に入り、情報、プレイリストに追加、リピート、シャッフル、速度、A–Bループ、スリープタイマー、イコライザー、通知から操作できるバックグラウンド再生。ビデオプレーヤーには画面回転と全画面ボタン、ダブルタップでスキップ、縦スワイプで明るさ（左）と音量（右）の調整があります。\n• 画像ギャラリー：ギャラリー、フォルダー、コレクションのボタン。リストまたはグリッド表示（1ページ60枚）で、3点ボタンからお気に入りに追加、コレクションに追加などができます。コレクションはプレイリストと同じ仕組みです。\n• フォルダー、プレイリスト/コレクション、お気に入りは、オーディオ、ビデオ、画像ごとに別々です。\n• 「メディア設定」ボタンにはプレーヤー設定と、設定とすべてのリストのエクスポート/インポートがあります。\n• ゲームアセットのメディアビューアにあるメディアプレーヤーのアイコンで、そのアセットをメディアプレーヤーで開けます。\n• シークバーはタップした位置へ直接ジャンプします。\n• アプリで開く：ファイルマネージャーや共有/送信メニューからのファイルを FuruArc で開けます。メディアはメディアプレーヤー、テキストとアーカイブは対応する機能、不明な形式はファイル検査で直接開きます。システム設定でオフにできます。\n• キュー／ギャラリーに適用: フォルダー、お気に入り、コレクション、プレイリストをタップします。キュー（ギャラリー）が空なら直接読み込まれ、内容がある場合は「キューに適用」ウィンドウで「読み込む」（置き換え、確認の警告あり）か「追加」を選べます。フォルダーの︙メニューには「キューに読み込む」「キューに追加」があります。キューを空にするとプレーヤーも空になります。\n• 動画プレーヤー: プレイリストアイコンの隣の字幕アイコンで SRT、VTT、ASS/SSA 字幕ファイル（UTF-8）をアップロードできます。アプリを開いている間のみ有効です。\n• 音声の通知はメディア形式です: カバー、タイトル、アーティスト、時間付きシークバー、お気に入り/前へ/再生・一時停止/次へ/閉じるボタン。\n• 「アプリで開く」は一時的です: 開いたメディアはギャラリー、プレーヤー、キューを上書きせず、メディアプレーヤー画面を離れると元に戻ります。\n• 検索: 選択モードアイコンの左にある虫眼鏡アイコンで検索欄の表示/非表示を切り替えます（キューとギャラリー）。選択モードの削除は確認が表示されます。\n• フォルダー/お気に入り/コレクション/プレイリスト: ︙メニューに「内容を見る」（検索とページ付きプレビュー）と「空にする」があります。「キュー/ギャラリーに読み込む」は上書きの警告を直接表示します。\n• メディア設定: 「リストの並べ替え」（ドラッグ／上下ボタン）、音声と動画で別々の「最後の位置を記憶」（初期はオフ）、字幕・歌詞の自動読み込みと文字サイズ。\n• 最後に再生した音声と動画は位置とともに、アプリを再び開いたときに一時停止状態で復元されます。動画プレーヤーを出て戻ったときも、再生を始めずに最後の位置から続きます。\n• 音声プレーヤーの同期歌詞（.lrc）と動画プレーヤーの字幕: 同名ファイルを自動検索し、手動選択、±0.5秒の調整、文字サイズ変更ができます。位置ブックマークとピクチャーインピクチャーも使えます。\n• 動画の全画面: 画面端（ステータス/ナビゲーション領域）からのスワイプでは明るさや音量は変わりません。 | 媒体播放器位于辅助工具标签页，包含三个菜单：图片库、音频播放器和视频播放器。\n• 音频和视频播放器顶部有四个按钮：播放器、队列、文件夹和播放列表。\n• 文件夹：点按“添加文件夹”并选择文件夹；只会列出文件夹名称（开启“此文件夹及子文件夹”可同时扫描子文件夹）。点按文件夹即可扫描，其内容将成为队列。“添加文件”可把单个文件追加到队列。\n• 队列：显示封面、标题、艺术家、专辑和时长，每页 50 项（可调整）。用上/下箭头调整顺序，三点按钮提供歌曲信息、下一首播放、从队列移除、添加到收藏、添加到播放列表、分享…和在文件检查中打开。\n• 播放列表：点按“添加播放列表”新建。列表以 3 列显示，三点按钮可重命名和删除。“收藏”始终排在第一位，不能重命名或删除。点按列表即可载入队列。\n• 播放器：封面、标题、收藏、信息、添加到播放列表、循环、随机、倍速、A–B 循环、睡眠定时、均衡器，以及带通知控制的后台播放。视频播放器还有旋转屏幕和全屏按钮、双击快进/快退，以及上下滑动调节亮度（左）和音量（右）。\n• 图片库：图库、文件夹和收藏集按钮。图库可用列表或网格显示（每页 60 张），三点按钮提供添加到收藏、添加到收藏集等。收藏集的用法与播放列表相同。\n• 文件夹、播放列表/收藏集和收藏对音频、视频和图片是分开的。\n• “媒体设置”按钮包含播放器设置，以及设置和所有列表的导出与导入。\n• 在游戏资源中，媒体查看器带有媒体播放器图标，可在媒体播放器中打开该资源。\n• 进度条会直接跳到点按的位置。\n• 打开方式：可从文件管理器或“分享/发送到”菜单用 FuruArc 打开文件。媒体在媒体播放器中打开，文本和压缩包格式在对应功能中打开，未知格式直接在文件检查中打开。可在系统设置中关闭。\n• 应用到队列/图片库：点击文件夹、收藏、收藏集或播放列表。若队列（图片库）为空则直接载入；否则会出现“应用到队列”窗口，可选择“载入”（替换，带确认警告）或“添加”（追加）。文件夹的三点菜单有“载入队列”和“添加到队列”。清空队列时播放器也会清空。\n• 视频播放器：播放列表图标旁的字幕图标可上传 SRT、VTT 或 ASS/SSA 字幕文件（UTF-8），仅在应用打开期间有效。\n• 音频通知为媒体样式：封面、标题、艺术家、带时间的进度条，以及收藏、上一首、播放/暂停、下一首、关闭按钮。\n• “打开方式”是临时的：打开的媒体不会覆盖您的图片库、播放器和队列，离开媒体播放器界面后会恢复。\n• 搜索：选择模式图标左侧的放大镜图标可显示/隐藏搜索框（队列和图片库）。选择模式下删除前会要求确认。\n• 文件夹/收藏/收藏集/播放列表：三点菜单提供“查看内容”（带搜索和分页的预览）和“清空”。“载入队列/图片库”会直接显示覆盖警告。\n• 媒体设置：“列表排序方式”（拖动模式或上下箭头）、音频和视频各自独立的“记住上次位置”（默认关闭），以及自动字幕和歌词及其字号。\n• 再次打开应用时，会以暂停状态恢复上次播放的音频和视频及其位置。离开再进入视频播放器也会从上次位置继续，且不会自动开始播放。\n• 音频播放器的同步歌词（.lrc）和视频播放器的字幕：按同名文件自动查找，可手动选择、调整 ±0.5 秒并更改字号。播放器中还提供位置书签和画中画。\n• 视频全屏：从屏幕边缘（状态栏/导航栏区域）滑动不会改变亮度或音量。 | 미디어 플레이어는 지원 도구 탭에 있으며 이미지 갤러리, 오디오 플레이어, 비디오 플레이어 세 메뉴가 있습니다.\n• 오디오/비디오 플레이어 상단에는 플레이어, 대기열, 폴더, 재생목록 네 개의 버튼이 있습니다.\n• 폴더: "폴더 추가"를 눌러 폴더를 선택하면 폴더 이름만 목록으로 표시됩니다("이 폴더와 하위 폴더"를 켜면 하위 폴더도 검색). 폴더를 누르면 검색되고 그 내용이 대기열이 됩니다. "파일 추가"는 개별 파일을 대기열에 추가합니다.\n• 대기열: 커버, 제목, 아티스트, 앨범, 길이를 표시하며 페이지당 50개(변경 가능)입니다. 위/아래 화살표로 순서를 바꾸고, 점 세 개 버튼으로 곡 정보, 다음에 재생, 대기열에서 삭제, 즐겨찾기에 추가, 재생목록에 추가, 공유…, 파일 검사에서 열기를 선택할 수 있습니다.\n• 재생목록: "재생목록 추가"로 만듭니다. 3열로 표시되며 점 세 개 버튼으로 이름 바꾸기와 삭제를 할 수 있습니다. "즐겨찾기"는 항상 맨 앞에 있으며 이름을 바꾸거나 삭제할 수 없습니다. 목록을 누르면 대기열로 불러옵니다.\n• 플레이어: 커버, 제목, 즐겨찾기, 정보, 재생목록에 추가, 반복, 셔플, 속도, A–B 반복, 수면 타이머, 이퀄라이저, 알림으로 제어하는 백그라운드 재생. 비디오 플레이어에는 화면 회전과 전체 화면 버튼, 두 번 탭하여 건너뛰기, 세로 스와이프로 밝기(왼쪽)와 볼륨(오른쪽) 조절이 있습니다.\n• 이미지 갤러리: 갤러리, 폴더, 컬렉션 버튼. 목록 또는 격자(페이지당 60장)로 볼 수 있고, 점 세 개 버튼으로 즐겨찾기에 추가, 컬렉션에 추가 등을 할 수 있습니다. 컬렉션은 재생목록과 같은 방식입니다.\n• 폴더, 재생목록/컬렉션, 즐겨찾기는 오디오, 비디오, 이미지별로 따로 관리됩니다.\n• "미디어 설정" 버튼에는 플레이어 설정과, 설정 및 모든 목록의 내보내기/가져오기가 있습니다.\n• 게임 에셋의 미디어 뷰어에 있는 미디어 플레이어 아이콘으로 해당 에셋을 미디어 플레이어에서 열 수 있습니다.\n• 탐색 막대가 누른 위치로 바로 이동합니다.\n• 다음으로 열기: 파일 관리자나 공유/보내기 메뉴의 파일을 FuruArc로 열 수 있습니다. 미디어는 미디어 플레이어, 텍스트와 아카이브는 해당 기능, 알 수 없는 형식은 파일 검사에서 바로 열립니다. 시스템 설정에서 끌 수 있습니다.\n• 대기열/갤러리에 적용: 폴더, 즐겨찾기, 컬렉션 또는 재생목록을 누르세요. 대기열(갤러리)이 비어 있으면 바로 불러오고, 내용이 있으면 “대기열에 적용” 창에서 “불러오기”(교체, 확인 경고 포함) 또는 “추가”를 선택합니다. 폴더의 점 세 개 메뉴에는 “대기열에 불러오기”와 “대기열에 추가”가 있습니다. 대기열을 비우면 플레이어도 비워집니다.\n• 동영상 플레이어: 재생목록 아이콘 옆 자막 아이콘으로 SRT, VTT, ASS/SSA 자막 파일(UTF-8)을 업로드합니다. 앱이 열려 있는 동안만 유지됩니다.\n• 오디오 알림은 미디어 스타일입니다: 커버, 제목, 아티스트, 시간이 있는 탐색 막대, 즐겨찾기/이전/재생·일시정지/다음/닫기 버튼.\n• “다음으로 열기”는 임시입니다: 열린 미디어는 갤러리, 플레이어, 대기열을 덮어쓰지 않으며 미디어 플레이어 화면을 나가면 복원됩니다.\n• 검색: 선택 모드 아이콘 왼쪽의 돋보기 아이콘으로 검색창을 표시/숨깁니다(대기열과 갤러리). 선택 모드에서 삭제하기 전에 확인 창이 표시됩니다.\n• 폴더/즐겨찾기/컬렉션/재생목록: 점 세 개 메뉴에 “내용 보기”(검색과 페이지가 있는 미리보기)와 “비우기”가 있습니다. “대기열/갤러리에 불러오기”는 덮어쓰기 경고를 바로 표시합니다.\n• 미디어 설정: “목록 정렬 방식”(드래그 모드 또는 위/아래 버튼), 오디오와 동영상 각각의 “마지막 위치 기억”(기본값 꺼짐), 자막·가사 자동 불러오기와 글자 크기.\n• 마지막으로 재생한 오디오와 동영상은 위치와 함께 앱을 다시 열 때 일시정지 상태로 복원됩니다. 동영상 플레이어를 나갔다 다시 들어와도 재생을 시작하지 않고 마지막 위치부터 이어집니다.\n• 오디오 플레이어의 동기화 가사(.lrc)와 동영상 플레이어의 자막: 같은 이름의 파일을 자동으로 찾고, 직접 선택하거나 ±0.5초 조절, 글자 크기 변경이 가능합니다. 위치 북마크와 PIP도 사용할 수 있습니다.\n• 동영상 전체 화면: 화면 가장자리(상태/탐색 영역)에서 스와이프해도 밝기나 볼륨이 바뀌지 않습니다.
"""

    const val T22 = """
Bukan bundle UnityFS | UnityFSバンドルではありません | 不是 UnityFS 包 | UnityFS 번들이 아니에요
Header Unity terpotong | Unityのヘッダーが途切れています | Unity 头部被截断 | Unity 헤더가 잘렸어요
Data Unity terpotong | Unityのデータが途切れています | Unity 数据被截断 | Unity 데이터가 잘렸어요
String Unity tidak berakhir | Unityの文字列が終了していません | Unity 字符串没有结束 | Unity 문자열이 끝나지 않아요
Blok Unity tidak lengkap | Unityのブロックが不完全です | Unity 块不完整 | Unity 블록이 불완전해요
Kompresi Unity {0} tidak dikenal | 不明なUnity圧縮方式 {0} | 未知的 Unity 压缩方式 {0} | 알 수 없는 Unity 압축 {0}
Versi UnityFS {0} belum didukung | UnityFSバージョン {0} は未対応です | 暂不支持 UnityFS 版本 {0} | UnityFS 버전 {0}은(는) 아직 지원되지 않아요
Ukuran info blok Unity tidak valid | Unityのブロック情報サイズが無効です | Unity 块信息大小无效 | Unity 블록 정보 크기가 올바르지 않아요
Kompresi info blok tidak dikenal | ブロック情報の圧縮方式が不明です | 未知的块信息压缩方式 | 알 수 없는 블록 정보 압축이에요
File terpotong: ukuran header {0} > {1} | ファイルが途切れています: ヘッダーサイズ {0} > {1} | 文件被截断：头部大小 {0} > {1} | 파일이 잘렸어요: 헤더 크기 {0} > {1}
Info blok Unity di luar file | Unityのブロック情報がファイル外です | Unity 块信息超出文件范围 | Unity 블록 정보가 파일 밖에 있어요
Info blok terpotong | ブロック情報が途切れています | 块信息被截断 | 블록 정보가 잘렸어요
Jumlah blok Unity tidak valid | Unityのブロック数が無効です | Unity 块数量无效 | Unity 블록 수가 올바르지 않아요
Blok Unity terlalu besar | Unityのブロックが大きすぎます | Unity 块过大 | Unity 블록이 너무 커요
Data blok Unity melewati akhir file | Unityのブロックデータがファイル末尾を超えています | Unity 块数据超出文件末尾 | Unity 블록 데이터가 파일 끝을 넘어요
Jumlah node Unity tidak valid | Unityのノード数が無効です | Unity 节点数量无效 | Unity 노드 수가 올바르지 않아요
Node Unity di luar data: {0} | Unityのノードがデータ外です: {0} | Unity 节点超出数据范围：{0} | Unity 노드가 데이터 밖에 있어요: {0}
Bundle Unity tidak berisi file | Unityバンドルにファイルがありません | Unity 包不包含文件 | Unity 번들에 파일이 없어요
Memori tidak cukup untuk membuka blok {0} MB | {0} MBのブロックを開くメモリが足りません | 内存不足，无法打开 {0} MB 的块 | {0} MB 블록을 열 메모리가 부족해요
Entri Unity tidak valid | Unityのエントリが無効です | Unity 条目无效 | Unity 항목이 올바르지 않아요
Data Unity berakhir lebih awal: {0} | Unityのデータが途中で終わっています: {0} | Unity 数据提前结束：{0} | Unity 데이터가 일찍 끝났어요: {0}
Tidak ada file untuk dikemas | パックするファイルがありません | 没有可打包的文件 | 묶을 파일이 없어요
Ukuran file berubah saat dikemas: {0} | パック中にファイルサイズが変わりました: {0} | 打包时文件大小发生变化：{0} | 묶는 중 파일 크기가 바뀌었어요: {0}
Data LZMA terlalu pendek | LZMAデータが短すぎます | LZMA 数据过短 | LZMA 데이터가 너무 짧아요
Properti LZMA tidak valid | LZMAのプロパティが無効です | LZMA 属性无效 | LZMA 속성이 올바르지 않아요
Data LZMA rusak | LZMAデータが壊れています | LZMA 数据已损坏 | LZMA 데이터가 손상됐어요
Data LZMA berakhir lebih awal | LZMAデータが途中で終わっています | LZMA 数据提前结束 | LZMA 데이터가 일찍 끝났어요
Data LZ4 terpotong | LZ4データが途切れています | LZ4 数据被截断 | LZ4 데이터가 잘렸어요
Data LZ4 rusak | LZ4データが壊れています | LZ4 数据已损坏 | LZ4 데이터가 손상됐어요
Ukuran hasil LZ4 tidak cocok | LZ4の出力サイズが一致しません | LZ4 输出大小不匹配 | LZ4 출력 크기가 맞지 않아요
File indeks tidak ditemukan — pilih lagi di opsi | インデックスファイルが見つかりません — オプションで選び直してください | 找不到索引文件 — 请在选项中重新选择 | 인덱스 파일을 찾을 수 없어요 — 옵션에서 다시 선택하세요
Bukan file indeks Eushully (SYS4INI.BIN / SYS5INI.BIN / .AAI) | Eushullyのインデックスファイルではありません (SYS4INI.BIN / SYS5INI.BIN / .AAI) | 不是 Eushully 索引文件 (SYS4INI.BIN / SYS5INI.BIN / .AAI) | Eushully 인덱스 파일이 아니에요 (SYS4INI.BIN / SYS5INI.BIN / .AAI)
File indeks terpotong | インデックスファイルが途切れています | 索引文件被截断 | 인덱스 파일이 잘렸어요
Ukuran indeks tidak valid | インデックスサイズが無効です | 索引大小无效 | 인덱스 크기가 올바르지 않아요
Ini file indeks, bukan arsip. Buka file .ALF (mis. DATA1.ALF) dan pilih file indeks ini di opsi | これはインデックスファイルで、アーカイブではありません。.ALFファイル (例: DATA1.ALF) を開き、オプションでこのインデックスを選んでください | 这是索引文件，不是压缩包。请打开 .ALF 文件（如 DATA1.ALF），并在选项中选择此索引 | 이것은 인덱스 파일이며 아카이브가 아니에요. .ALF 파일(예: DATA1.ALF)을 열고 옵션에서 이 인덱스를 선택하세요
Pilih File indeks (SYS4INI.BIN / SYS5INI.BIN / .AAI) di opsi | オプションでインデックスファイル (SYS4INI.BIN / SYS5INI.BIN / .AAI) を選んでください | 请在选项中选择索引文件 (SYS4INI.BIN / SYS5INI.BIN / .AAI) | 옵션에서 인덱스 파일(SYS4INI.BIN / SYS5INI.BIN / .AAI)을 선택하세요
Indeks kosong | インデックスが空です | 索引为空 | 인덱스가 비어 있어요
Indeks Eushully tidak valid | Eushullyのインデックスが無効です | Eushully 索引无效 | Eushully 인덱스가 올바르지 않아요
ALF "{0}" tidak ada di indeks. Isi "Nama ALF di indeks" dengan salah satu: {1} | ALF「{0}」はインデックスにありません。「インデックス内のALF名」に次のいずれかを入力してください: {1} | 索引中没有 ALF“{0}”。请在“索引中的 ALF 名称”中填入以下之一：{1} | ALF "{0}"이(가) 인덱스에 없어요. "인덱스의 ALF 이름"에 다음 중 하나를 입력하세요: {1}
Jumlah file indeks tidak valid | インデックスのファイル数が無効です | 索引中的文件数量无效 | 인덱스의 파일 수가 올바르지 않아요
Tidak ada file yang cocok untuk "{0}" — pastikan indeks dan ALF dari game yang sama | 「{0}」に一致するファイルがありません — インデックスとALFが同じゲームのものか確認してください | 没有与“{0}”匹配的文件 — 请确认索引和 ALF 来自同一个游戏 | "{0}"에 맞는 파일이 없어요 — 인덱스와 ALF가 같은 게임의 것인지 확인하세요
Pengemasan ALF belum didukung | ALFのパックは未対応です | 暂不支持打包 ALF | ALF 묶기는 아직 지원되지 않아요
Bukan arsip WARC ShiinaRio | ShiinaRioのWARCアーカイブではありません | 不是 ShiinaRio WARC 压缩包 | ShiinaRio WARC 아카이브가 아니에요
WARC versi 1.{0} memakai enkripsi per judul game — belum didukung (hanya WARC 1.1 yang terbaca) | WARCバージョン 1.{0} はタイトルごとの暗号化を使用しています — 未対応です (読めるのはWARC 1.1のみ) | WARC 版本 1.{0} 使用按游戏区分的加密 — 暂不支持（仅可读取 WARC 1.1） | WARC 버전 1.{0}은(는) 타이틀별 암호화를 써서 아직 지원되지 않아요 (WARC 1.1만 읽을 수 있어요)
Offset indeks WARC tidak valid | WARCのインデックスオフセットが無効です | WARC 索引偏移无效 | WARC 인덱스 오프셋이 올바르지 않아요
Indeks WARC terlalu besar | WARCのインデックスが大きすぎます | WARC 索引过大 | WARC 인덱스가 너무 커요
Indeks WARC tidak terbaca (mungkin skema enkripsi lain) | WARCのインデックスを読み取れません (別の暗号化方式の可能性) | 无法读取 WARC 索引（可能是其他加密方案） | WARC 인덱스를 읽을 수 없어요 (다른 암호화 방식일 수 있어요)
Entri terlalu besar | エントリが大きすぎます | 条目过大 | 항목이 너무 커요
Data YPK rusak: {0} | YPKデータが壊れています: {0} | YPK 数据已损坏：{0} | YPK 데이터가 손상됐어요: {0}
Pengemasan YH1 belum didukung: {0} | YH1圧縮は未対応です: {0} | 暂不支持 YH1 压缩：{0} | YH1 압축은 아직 지원되지 않아요: {0}
Pengemasan YLZ belum didukung: {0} | YLZ圧縮は未対応です: {0} | 暂不支持 YLZ 压缩：{0} | YLZ 압축은 아직 지원되지 않아요: {0}
Pengemasan WARC belum didukung | WARCのパックは未対応です | 暂不支持打包 WARC | WARC 묶기는 아직 지원되지 않아요
Index file (SYS4INI.BIN / SYS5INI.BIN / .AAI) | インデックスファイル (SYS4INI.BIN / SYS5INI.BIN / .AAI) | 索引文件 (SYS4INI.BIN / SYS5INI.BIN / .AAI) | 인덱스 파일 (SYS4INI.BIN / SYS5INI.BIN / .AAI)
Required: the ALF only holds data. Pick the index from the same game folder. | 必須: ALFにはデータしかありません。同じゲームフォルダのインデックスを選んでください。 | 必填：ALF 只包含数据。请选择同一游戏文件夹中的索引。 | 필수: ALF에는 데이터만 있어요. 같은 게임 폴더의 인덱스를 선택하세요.
ALF name in the index (optional) | インデックス内のALF名 (任意) | 索引中的 ALF 名称（可选） | 인덱스의 ALF 이름 (선택)
Only if the file was renamed (for example DATA1.ALF). | ファイル名を変更した場合のみ (例: DATA1.ALF)。 | 仅在文件被重命名时填写（例如 DATA1.ALF）。 | 파일 이름을 바꾼 경우에만 입력하세요 (예: DATA1.ALF).
Bundle format version | バンドル形式のバージョン | 包格式版本 | 번들 형식 버전
7 (Unity 2019.4 and newer) | 7 (Unity 2019.4 以降) | 7（Unity 2019.4 及更新） | 7 (Unity 2019.4 이상)
6 (Unity 5.6 - 2019.3) | 6 (Unity 5.6 - 2019.3) | 6 (Unity 5.6 - 2019.3) | 6 (Unity 5.6 - 2019.3)
Unity version string | Unityバージョン文字列 | Unity 版本字符串 | Unity 버전 문자열
Use the Unity version of the game (shown in the original bundle's header). | ゲームのUnityバージョンを入力してください (元のバンドルのヘッダーに表示されます)。 | 填写游戏的 Unity 版本（可在原包头部看到）。 | 게임의 Unity 버전을 입력하세요 (원본 번들 헤더에 표시돼요).
"""

    const val T23 = """
Pilih File indeks asli di opsi | オプションで元のインデックスファイルを選んでください | 请在选项中选择原始索引文件 | 옵션에서 원본 인덱스 파일을 선택하세요
Isi Nama ALF di indeks | インデックス内のALF名を入力してください | 请填写索引中的 ALF 名称 | 인덱스의 ALF 이름을 입력하세요
Indeks versi 3 (S3IN) belum didukung untuk dikemas | バージョン3のインデックス (S3IN) のパックは未対応です | 暂不支持打包版本 3 索引 (S3IN) | 버전 3 인덱스(S3IN) 묶기는 아직 지원되지 않아요
File berikut ada di indeks tetapi tidak ada di folder: {0} | 次のファイルはインデックスにありますがフォルダにありません: {0} | 以下文件在索引中但不在文件夹中：{0} | 다음 파일은 인덱스에 있지만 폴더에 없어요: {0}
ALF melebihi 4 GB | ALFが4 GBを超えています | ALF 超过 4 GB | ALF가 4 GB를 넘어요
Nama terlalu panjang (maks 15 byte): {0} | 名前が長すぎます (最大15バイト): {0} | 名称过长（最多 15 字节）：{0} | 이름이 너무 길어요 (최대 15바이트): {0}
Original index file (SYS4INI.BIN / SYS5INI.BIN / .AAI) | 元のインデックスファイル (SYS4INI.BIN / SYS5INI.BIN / .AAI) | 原始索引文件 (SYS4INI.BIN / SYS5INI.BIN / .AAI) | 원본 인덱스 파일 (SYS4INI.BIN / SYS5INI.BIN / .AAI)
Required: its header and the other ALF entries are kept; only this ALF's offsets and sizes change. | 必須: ヘッダーと他のALFのエントリは維持され、このALFのオフセットとサイズだけが変わります。 | 必填：其头部和其他 ALF 的条目会保留，只修改此 ALF 的偏移和大小。 | 필수: 헤더와 다른 ALF 항목은 유지되고 이 ALF의 오프셋과 크기만 바뀌어요.
ALF name in the index | インデックス内のALF名 | 索引中的 ALF 名称 | 인덱스의 ALF 이름
Which ALF of the index is rebuilt (for example DATA1.ALF). A new index is saved next to the ALF. | インデックスのどのALFを再構築するか (例: DATA1.ALF)。新しいインデックスはALFの隣に保存されます。 | 重建索引中的哪个 ALF（例如 DATA1.ALF）。新索引会保存在 ALF 旁边。 | 인덱스의 어느 ALF를 다시 만들지 (예: DATA1.ALF). 새 인덱스는 ALF 옆에 저장돼요.
"""

    const val T24 = """
Passed, but packing the unpacked files again gives a different archive (same files; can be normal if the format stores a time or random data) | 合格ですが、展開したファイルを再びパックすると別のアーカイブになります (ファイルは同じ。形式が時刻や乱数を保存する場合は正常なことがあります) | 已通过，但把解包的文件再次打包会得到不同的压缩包（文件相同；若格式保存时间或随机数据，则可能属正常） | 통과했지만 푼 파일을 다시 묶으면 다른 아카이브가 됩니다 (파일은 동일. 형식이 시간이나 난수를 저장하면 정상일 수 있어요)
The archive packed again has different data: {0} | 再パックしたアーカイブのデータが異なります: {0} | 再次打包的压缩包数据不同：{0} | 다시 묶은 아카이브의 데이터가 달라요: {0}
File SHA-256 does not match the expected one: {0} | ファイルのSHA-256が期待値と一致しません: {0} | 文件的 SHA-256 与预期不符：{0} | 파일의 SHA-256이 기대값과 달라요: {0}
No text was found in the sample script (the sample may not match the script format) | サンプルスクリプトにテキストが見つかりませんでした (サンプルが形式に合っていない可能性があります) | 示例脚本中未找到文本（示例可能与脚本格式不符） | 샘플 스크립트에서 텍스트를 찾지 못했어요 (샘플이 스크립트 형식과 맞지 않을 수 있어요)
Importing unchanged texts changed the script | テキストを変更せずに取り込んだのにスクリプトが変わりました | 在不修改文本的情况下导入，脚本却发生了变化 | 텍스트를 바꾸지 않고 가져왔는데 스크립트가 바뀌었어요
Importing changed texts did not work: {0} | 変更したテキストの取り込みに失敗しました: {0} | 导入修改后的文本失败：{0} | 변경한 텍스트 가져오기가 실패했어요: {0}
 · also accepted by: {0} |  · 他に受け入れる形式: {0} |  · 也被以下格式接受：{0} |  · 다음 형식도 인식해요: {0}
"""

    const val T25 = """
This format can only be packed with all the files of the archive (an index decides the content), so all files are tested and the new archive is compared byte for byte | この形式はアーカイブのすべてのファイルでしかパックできません（インデックスが内容を決めます）。そのため、すべてのファイルをテストし、新しいアーカイブをバイト単位で比較します | 此格式只能用压缩包的全部文件打包（由索引决定内容），因此会测试所有文件，并将新压缩包与原压缩包逐字节比较 | 이 형식은 아카이브의 모든 파일로만 묶을 수 있어요(인덱스가 내용을 정해요). 그래서 모든 파일을 테스트하고 새 아카이브를 바이트 단위로 비교해요
Some formats can only be read with special settings (for example an index file or the archive name). Open Unpack Archive below, fill in the settings and the archive is checked again automatically. | 一部の形式は、インデックスファイルやアーカイブ名など特別な設定がないと読み込めません。下のアーカイブを展開を開いて設定を入力すると、アーカイブが自動的に再確認されます。 | 某些格式只有配合特殊设置（例如索引文件或压缩包名称）才能读取。请打开下方的解包压缩包，填写设置，压缩包会自动重新检查。 | 일부 형식은 인덱스 파일이나 아카이브 이름 같은 특별한 설정이 있어야 읽을 수 있어요. 아래의 아카이브 풀기를 열어 설정을 입력하면 아카이브를 자동으로 다시 확인해요.
One random file | 1つのランダムなファイル | 1 个随机文件 | 무작위 파일 1개
Several random files | 複数のランダムなファイル | 多个随机文件 | 무작위 파일 여러 개
All files (up to the size limit) | すべてのファイル（サイズ上限まで） | 所有文件（不超过大小限制） | 모든 파일(크기 제한까지)
All files + compare byte for byte with the original archive | すべてのファイル + 元のアーカイブとバイト単位で比較 | 所有文件 + 与原压缩包逐字节比较 | 모든 파일 + 원본 아카이브와 바이트 단위로 비교
Files to test | テストするファイル数 | 测试的文件数 | 테스트할 파일 수
Number of random files | ランダムなファイルの数 | 随机文件数量 | 무작위 파일 개수
Specific file name (empty = random) | 特定のファイル名（空欄 = ランダム） | 指定文件名（留空 = 随机） | 특정 파일 이름(비우면 무작위)
Random seed (empty = new) | 乱数シード（空欄 = 新規） | 随机种子（留空 = 新建） | 무작위 시드(비우면 새로 생성)
Save samples to a folder | サンプルをフォルダーに保存 | 将样本保存到文件夹 | 샘플을 폴더에 저장
Samples saved | サンプルを保存しました | 样本已保存 | 샘플을 저장했어요
Could not save the samples | サンプルを保存できませんでした | 无法保存样本 | 샘플을 저장하지 못했어요
Test this format | この形式をテスト | 测试此格式 | 이 형식 테스트
{0} files tested: {1} ({2}) | {0}個のファイルをテスト: {1} ({2}) | 已测试 {0} 个文件：{1}（{2}） | 파일 {0}개 테스트: {1} ({2})
File tested: {0} ({1}) | テストしたファイル: {0} ({1}) | 测试的文件：{0}（{1}） | 테스트한 파일: {0} ({1})
Random seed: {0} (enter it in the Seed field to repeat the same test) | 乱数シード: {0}（同じテストを繰り返すには、この数値をシード欄に入力） | 随机种子：{0}（在种子栏输入此数字可重复相同的测试） | 무작위 시드: {0} (같은 테스트를 반복하려면 시드 칸에 이 숫자를 입력)
No file named {0} in the archive | アーカイブに{0}というファイルはありません | 压缩包中没有名为 {0} 的文件 | 아카이브에 {0}라는 파일이 없어요
Too much data for this mode ({0}; limit {1}) | このモードにはデータが多すぎます（{0}、上限 {1}） | 此模式的数据量过大（{0}；上限 {1}） | 이 모드에는 데이터가 너무 많아요({0}, 한도 {1})
The new archive is identical to the original, byte for byte | 新しいアーカイブは元のアーカイブとバイト単位で同一です | 新压缩包与原压缩包逐字节完全相同 | 새 아카이브가 원본과 바이트 단위로 똑같아요
Differs from the original from offset {0}, inside the data of {1}; {2} bytes differ (can be normal if the format stores a time, random data or another order) | 元のアーカイブとオフセット{0}から異なります（{1}のデータ内）。{2}バイトが異なります（形式が時刻・乱数・別の順序を保存する場合は正常なこともあります） | 与原压缩包从偏移 {0} 起不同，位于 {1} 的数据内；共 {2} 字节不同（如果格式保存时间、随机数据或不同顺序，这可能是正常的） | 원본과 오프셋 {0}부터 달라요({1}의 데이터 안). {2}바이트가 달라요(형식이 시간, 무작위 데이터, 다른 순서를 저장하면 정상일 수 있어요)
Differs from the original from offset {0}, in the header / index area; {1} bytes differ (can be normal if the format stores a time, random data or another order) | 元のアーカイブとオフセット{0}から異なります（ヘッダー/インデックス領域）。{1}バイトが異なります（形式が時刻・乱数・別の順序を保存する場合は正常なこともあります） | 与原压缩包从偏移 {0} 起不同，位于头部/索引区域；共 {1} 字节不同（如果格式保存时间、随机数据或不同顺序，这可能是正常的） | 원본과 오프셋 {0}부터 달라요(헤더/인덱스 영역). {1}바이트가 달라요(형식이 시간, 무작위 데이터, 다른 순서를 저장하면 정상일 수 있어요)
The new archive was unpacked again and all {0} files are identical (SHA-256 of the first {1}…) | 新しいアーカイブを再び展開し、{0}個のファイルすべてが一致しました（最初のファイルのSHA-256 {1}…） | 新压缩包已再次解包，{0} 个文件全部相同（第一个文件的 SHA-256 {1}…） | 새 아카이브를 다시 풀었고 파일 {0}개가 모두 같아요(첫 파일의 SHA-256 {1}…)
Test a format with a real archive: take one random file, pack it again and compare | 実際のアーカイブで形式をテストします。ランダムな1ファイルを取り出して再パックし、比較します | 用真实压缩包测试格式：随机取出一个文件，重新打包并比较 | 실제 아카이브로 형식을 테스트합니다. 무작위 파일 1개를 꺼내 다시 묶고 비교합니다
Choose an engine (format), then upload a real archive of that engine. The app extracts one random file from the archive, packs it into a new archive, unpacks that new archive and compares it with your original. There is no output folder; the result is recorded below. | エンジン（形式）を選び、そのエンジンの実際のアーカイブをアップロードします。アプリはアーカイブからランダムな1ファイルを取り出し、新しいアーカイブにパックし、それを展開して元のアーカイブと比較します。出力フォルダーはなく、結果は下に記録されます。 | 选择引擎（格式），然后上传该引擎的真实压缩包。应用会从压缩包中随机提取一个文件，打包成新的压缩包，再解包并与你的原压缩包比较。没有输出文件夹，结果记录在下方。 | 엔진(형식)을 고른 뒤 그 엔진의 실제 아카이브를 올리세요. 앱이 아카이브에서 무작위 파일 1개를 꺼내 새 아카이브로 묶고, 그 새 아카이브를 풀어 원본과 비교합니다. 출력 폴더는 없고 결과는 아래에 기록됩니다.
The new archive holds only the tested file, so its size differs from the original. The test shows that packing and unpacking work for this format; a real game may still reject an archive if its engine needs a key or a special layout. | 新しいアーカイブにはテストしたファイルだけが入るため、サイズは元と異なります。このテストは、この形式でパックと展開が動くことを示すものです。エンジンが鍵や特別なレイアウトを必要とする場合、実際のゲームはアーカイブを拒否することがあります。 | 新压缩包只包含被测试的文件，因此大小与原压缩包不同。此测试说明该格式的打包和解包可以正常工作；如果引擎需要密钥或特殊布局，真实游戏仍可能拒绝该压缩包。 | 새 아카이브에는 테스트한 파일만 들어 있어 크기가 원본과 다릅니다. 이 테스트는 이 형식의 묶기와 풀기가 동작함을 보여 줍니다. 엔진이 키나 특별한 구조를 요구하면 실제 게임은 아카이브를 거부할 수 있어요.
PASSED | 合格 | 通过 | 통과
Engine (Format) | エンジン（形式） | 引擎（格式） | 엔진(형식)
Choose an engine (format) | エンジン（形式）を選択 | 选择引擎（格式） | 엔진(형식) 선택
Archive to test | テストするアーカイブ | 要测试的压缩包 | 테스트할 아카이브
Checking the archive… | アーカイブを確認中… | 正在检查压缩包… | 아카이브 확인 중…
✓ Format matches · {0} files in the archive | ✓ 形式が一致しました · アーカイブ内に{0}個のファイル | ✓ 格式匹配 · 压缩包内有 {0} 个文件 | ✓ 형식이 일치해요 · 아카이브 안에 파일 {0}개
Unpack Archive | アーカイブを展開 | 解包压缩包 | 아카이브 풀기
Pack Archive | アーカイブをパック | 打包压缩包 | 아카이브 묶기
Maximum size of the extracted file | 展開するファイルの最大サイズ | 提取文件的最大大小 | 추출할 파일의 최대 크기
Enter a maximum size greater than 0. | 最大サイズに0より大きい数値を入力してください。 | 请输入大于 0 的最大大小。 | 최대 크기에 0보다 큰 숫자를 입력하세요.
This format has no pack settings. | この形式にはパック設定がありません。 | 此格式没有打包设置。 | 이 형식에는 묶기 설정이 없어요.
Format test results | フォーマットテストの結果 | 格式测试结果 | 포맷 테스트 결과
No file ≤ {0} in the archive ({1} files). Raise the maximum size. | アーカイブ内に{0}以下のファイルがありません（{1}個）。最大サイズを上げてください。 | 压缩包内没有 ≤ {0} 的文件（共 {1} 个）。请调大最大大小。 | 아카이브에 {0} 이하의 파일이 없어요(파일 {1}개). 최대 크기를 늘리세요.
Extracted from the original archive: {0} · {1} ms | 元のアーカイブから展開: {0} · {1} ms | 已从原压缩包提取：{0} · {1} ms | 원본 아카이브에서 추출: {0} · {1} ms
Packed into a new archive: {0} · {1} ms | 新しいアーカイブにパック: {0} · {1} ms | 已打包成新压缩包：{0} · {1} ms | 새 아카이브로 묶음: {0} · {1} ms
The new archive was unpacked again and the file is identical (SHA-256 {0}…) | 新しいアーカイブを再び展開し、ファイルは完全に一致しました (SHA-256 {0}…) | 新压缩包已再次解包，文件完全一致（SHA-256 {0}…） | 새 아카이브를 다시 풀었고 파일이 완전히 같아요 (SHA-256 {0}…)
File content differs after unpacking the new archive: {0} | 新しいアーカイブを展開するとファイルの内容が異なります: {0} | 从新压缩包解包后文件内容不同：{0} | 새 아카이브를 풀면 파일 내용이 달라요: {0}
The new archive holds {0} files, expected {1} | 新しいアーカイブには{0}個のファイルがあります（期待値: {1}） | 新压缩包包含 {0} 个文件，应为 {1} 个 | 새 아카이브에 파일이 {0}개 있어요(예상: {1}개)
The file name in the new archive differs: {0} | 新しいアーカイブ内のファイル名が異なります: {0} | 新压缩包中的文件名不同：{0} | 새 아카이브의 파일 이름이 달라요: {0}
Header compared with the original: first {0} of {1} bytes are equal | 元のヘッダーとの比較: 先頭{1}バイト中{0}バイトが一致 | 与原压缩包的头部比较：前 {1} 字节中有 {0} 字节相同 | 원본과 헤더 비교: 처음 {1}바이트 중 {0}바이트가 같아요
 (format signature lost) | （形式の識別子が失われています） | （格式标识丢失） |  (형식 식별자가 사라짐)
The new archive is not recognised as this format by automatic detection | 新しいアーカイブは自動検出でこの形式として認識されません | 新压缩包不会被自动检测识别为此格式 | 새 아카이브는 자동 감지에서 이 형식으로 인식되지 않아요
The new archive also matches: {0} | 新しいアーカイブは次の形式にも一致します: {0} | 新压缩包也匹配以下格式：{0} | 새 아카이브는 다음 형식과도 일치해요: {0}
Sizes: original archive {0}, new archive {1} | サイズ: 元のアーカイブ {0}、新しいアーカイブ {1} | 大小：原压缩包 {0}，新压缩包 {1} | 크기: 원본 아카이브 {0}, 새 아카이브 {1}
Could not extract from the original archive: {0} | 元のアーカイブから展開できませんでした: {0} | 无法从原压缩包提取：{0} | 원본 아카이브에서 추출하지 못했어요: {0}
Could not pack: {0} | パックできませんでした: {0} | 无法打包：{0} | 묶지 못했어요: {0}
Could not read the new archive: {0} | 新しいアーカイブを読み込めませんでした: {0} | 无法读取新压缩包：{0} | 새 아카이브를 읽지 못했어요: {0}
Convert to Basic Assets | 基本アセットに変換 | 转换为基础资源 | 기본 에셋으로 변환
Turn special assets into PNG, JPG, OGG or WAV | 特殊アセットをPNG、JPG、OGG、WAVに変換します | 将特殊资源转换为 PNG、JPG、OGG 或 WAV | 특수 에셋을 PNG, JPG, OGG, WAV로 변환합니다
Convert to Special Assets | 特殊アセットに変換 | 转换为特殊资源 | 특수 에셋으로 변환
Turn PNG, JPG, OGG or WAV back into special assets | PNG、JPG、OGG、WAVを特殊アセットに戻します | 将 PNG、JPG、OGG 或 WAV 转换回特殊资源 | PNG, JPG, OGG, WAV를 특수 에셋으로 되돌립니다
Converting to special assets is not available for this engine yet. It is available for Adv32 (Circus), Artemis, BGI, Kirikiri, Majiro, Siglus and Yu-Ris. CatSystem 2, EntisGLS and NeXAS cannot be written yet. | このエンジンでは特殊アセットへの変換はまだ利用できません。利用できるのは Adv32 (Circus)、Artemis、BGI、Kirikiri、Majiro、Siglus、Yu-Ris です。CatSystem 2、EntisGLS、NeXAS はまだ書き出せません。 | 此引擎暂不支持转换为特殊资源。目前支持 Adv32 (Circus)、Artemis、BGI、Kirikiri、Majiro、Siglus 和 Yu-Ris。CatSystem 2、EntisGLS 和 NeXAS 暂时无法写出。 | 이 엔진은 아직 특수 에셋으로 변환할 수 없어요. 현재 Adv32 (Circus), Artemis, BGI, Kirikiri, Majiro, Siglus, Yu-Ris에서 쓸 수 있어요. CatSystem 2, EntisGLS, NeXAS는 아직 쓸 수 없어요.
Output format | 出力形式 | 输出格式 | 출력 형식
G00 (from an image) | G00（画像から） | G00（来自图片） | G00 (이미지에서)
NWA (from audio) | NWA（音声から） | NWA（来自音频） | NWA (오디오에서)
RCT (from an image) | RCT（画像から） | RCT（来自图片） | RCT (이미지에서)
OVK (from OGG files) | OVK（OGGファイルから） | OVK（来自 OGG 文件） | OVK (OGG 파일에서)
A PNG, JPG, WebP or BMP image becomes a .g00. An image without transparency becomes G00 type 0 (24-bit); an image with transparency becomes type 2 (32-bit, one cut). With Compression set to Smaller the data is LZ-compressed (usually much smaller); with None it is stored as it is, which is faster but larger. The result was tested both ways with this app's G00 reader, but not with a real game, so try it on a copy first. | PNG、JPG、WebP、BMP 画像を .g00 にします。透明部分のない画像は G00 タイプ0（24ビット）、透明部分のある画像はタイプ2（32ビット、カット1つ）になります。圧縮を「小さく」にするとデータを LZ 圧縮します（通常はかなり小さくなります）。「なし」ではそのまま格納するため、高速ですがサイズは大きくなります。このアプリの G00 リーダーでは往復の確認済みですが、実際のゲームでは未確認なので、まずコピーで試してください。 | PNG、JPG、WebP 或 BMP 图片会转换为 .g00。不含透明的图片生成 G00 类型 0（24 位），含透明的图片生成类型 2（32 位，单个切片）。压缩选“更小”时数据会做 LZ 压缩（通常小很多）；选“无”则原样存储，速度更快但文件更大。已用本应用的 G00 读取器做过往返测试，但尚未在真实游戏中测试，请先在副本上试用。 | PNG, JPG, WebP, BMP 이미지를 .g00으로 만들어요. 투명 부분이 없는 이미지는 G00 타입 0(24비트), 투명 부분이 있는 이미지는 타입 2(32비트, 컷 1개)가 돼요. 압축을 '작게'로 하면 데이터를 LZ로 압축해요(보통 훨씬 작아져요). '없음'은 그대로 저장해서 빠르지만 더 커요. 이 앱의 G00 리더로 왕복 확인은 했지만 실제 게임에서는 확인하지 못했으니 먼저 복사본으로 시험해 보세요.
Audio (WAV, OGG, MP3, M4A, FLAC, ...) becomes a .nwa holding uncompressed 16-bit PCM (mode -1), mono or stereo, so the file is larger than an original NWA. Lowering the sample rate or choosing mono makes it smaller. The result was tested both ways with this app's NWA reader, but not with a real game, so try it on a copy first. | 音声（WAV、OGG、MP3、M4A、FLAC など）を、非圧縮の16ビットPCM（モード -1）、モノラルまたはステレオの .nwa にします。元の NWA より大きくなりますが、サンプルレートを下げるかモノラルを選ぶと小さくなります。このアプリの NWA リーダーでは往復の確認済みですが、実際のゲームでは未確認なので、まずコピーで試してください。 | 音频（WAV、OGG、MP3、M4A、FLAC 等）会转换为 .nwa，内容为未压缩的 16 位 PCM（模式 -1），单声道或立体声，因此文件比原 NWA 大。降低采样率或选择单声道可以让文件变小。已用本应用的 NWA 读取器做过往返测试，但尚未在真实游戏中测试，请先在副本上试用。 | 오디오(WAV, OGG, MP3, M4A, FLAC 등)를 압축하지 않은 16비트 PCM(모드 -1) 모노 또는 스테레오 .nwa로 만들어요. 원본 NWA보다 파일이 커요. 샘플레이트를 낮추거나 모노를 고르면 작아져요. 이 앱의 NWA 리더로 왕복 확인은 했지만 실제 게임에서는 확인하지 못했으니 먼저 복사본으로 시험해 보세요.
A PNG, JPG, WebP or BMP image becomes an .rct (version 0, not encrypted, 24-bit, not compressed). Transparency is dropped because Majiro keeps it in a separate .rc8 file: for an image with transparency, also make the alpha mask with the RC8 (alpha mask) format and keep both files together. The result was tested both ways with this app's RCT reader, but not with a real game, so try it on a copy first. | PNG、JPG、WebP、BMP 画像を .rct（バージョン0、暗号化なし、24ビット、非圧縮）にします。Majiro は透明情報を別の .rc8 ファイルに持つため、透明部分は破棄されます。透明のある画像は、RC8（アルファマスク）形式でマスクも作り、2つのファイルを一緒に置いてください。このアプリの RCT リーダーでは往復の確認済みですが、実際のゲームでは未確認なので、まずコピーで試してください。 | PNG、JPG、WebP 或 BMP 图片会转换为 .rct（版本 0，无加密，24 位，未压缩）。由于 Majiro 将透明信息保存在单独的 .rc8 文件中，透明部分会被丢弃：含透明的图片请再用 RC8（透明度蒙版）格式生成蒙版，并将两个文件放在一起。已用本应用的 RCT 读取器做过往返测试，但尚未在真实游戏中测试，请先在副本上试用。 | PNG, JPG, WebP, BMP 이미지를 .rct(버전 0, 암호화 없음, 24비트, 비압축)로 만들어요. Majiro는 투명 정보를 별도의 .rc8 파일에 두기 때문에 투명 부분은 버려져요. 투명한 이미지는 RC8(알파 마스크) 형식으로 마스크도 만들어 두 파일을 함께 두세요. 이 앱의 RCT 리더로 왕복 확인은 했지만 실제 게임에서는 확인하지 못했으니 먼저 복사본으로 시험해 보세요.
An .ogg file becomes an .ovk with one entry (the number is taken from the digits in the file name, or 0). A .zip of .ogg files (for example the result of converting an OVK to basic assets) becomes one .ovk with all entries in name order. The Ogg data is stored as it is, unchanged. The result was tested both ways with this app's OVK reader, but not with a real game, so try it on a copy first. | .ogg ファイルを、エントリ1つの .ovk にします（番号はファイル名の数字、なければ0）。.ogg を含む .zip（例: OVK を基本アセットに変換した結果）は、名前順にすべてのエントリを入れた1つの .ovk になります。Ogg データは変更せずそのまま格納します。このアプリの OVK リーダーでは往復の確認済みですが、実際のゲームでは未確認なので、まずコピーで試してください。 | .ogg 文件会转换为含一个条目的 .ovk（编号取自文件名中的数字，没有则为 0）。包含 .ogg 的 .zip（例如把 OVK 转换为基础资源的结果）会按名称顺序转换为包含所有条目的单个 .ovk。Ogg 数据原样存入，不做修改。已用本应用的 OVK 读取器做过往返测试，但尚未在真实游戏中测试，请先在副本上试用。 | .ogg 파일은 항목 1개짜리 .ovk가 돼요(번호는 파일 이름의 숫자, 없으면 0). .ogg가 든 .zip(예: OVK를 기본 에셋으로 변환한 결과)은 이름 순서대로 모든 항목을 담은 .ovk 하나가 돼요. Ogg 데이터는 바꾸지 않고 그대로 넣어요. 이 앱의 OVK 리더로 왕복 확인은 했지만 실제 게임에서는 확인하지 못했으니 먼저 복사본으로 시험해 보세요.
TLG (from an image) | TLG（画像から） | TLG（来自图片） | TLG (이미지에서)
YCG (from an image) | YCG（画像から） | YCG（来自图片） | YCG (이미지에서)
PGD (from an image) | PGD（画像から） | PGD（来自图片） | PGD (이미지에서)
CRX (from an image) | CRX（画像から） | CRX（来自图片） | CRX (이미지에서)
RC8 (gray image) | RC8（グレー画像） | RC8（灰度图片） | RC8 (회색 이미지)
RC8 (alpha mask, name_.rc8) | RC8（アルファマスク、name_.rc8） | RC8（透明度蒙版，name_.rc8） | RC8 (알파 마스크, name_.rc8)
None (fast) | なし（高速） | 无（快速） | 없음 (빠름)
Smaller (slower) | 小さく（低速） | 更小（较慢） | 작게 (느림)
As source | 元のまま | 与原文件相同 | 원본 그대로
Channels | チャンネル | 声道 | 채널
An image becomes a TLG5.0 file (24-bit, or 32-bit when it has transparency) with the data stored raw, so it is larger than an original TLG. The result was tested both ways with this app's TLG reader, but not with a real game, so try it on a copy first. | 画像を TLG5.0 ファイル（24ビット、透明部分があれば32ビット）にします。データは生のまま格納するため、元の TLG より大きくなります。このアプリの TLG リーダーでは往復の確認済みですが、実際のゲームでは未確認なので、まずコピーで試してください。 | 图片会转换为 TLG5.0 文件（24 位，含透明时为 32 位），数据以原始方式存储，因此比原 TLG 大。已用本应用的 TLG 读取器做过往返测试，但尚未在真实游戏中测试，请先在副本上试用。 | 이미지를 TLG5.0 파일(24비트, 투명이 있으면 32비트)로 만들어요. 데이터를 원본 그대로 저장해서 원래 TLG보다 커요. 이 앱의 TLG 리더로 왕복 확인은 했지만 실제 게임에서는 확인하지 못했으니 먼저 복사본으로 시험해 보세요.
An image becomes a Yu-Ris .ycg (method 1: BGRA pixels in one zlib block). Compression Smaller uses the strongest zlib level, None the fastest. The result was tested both ways with this app's YCG reader, but not with a real game, so try it on a copy first. | 画像を Yu-Ris の .ycg（メソッド1: BGRA ピクセルを1つの zlib ブロックに格納）にします。圧縮「小さく」は最も強い zlib レベル、「なし」は最速です。このアプリの YCG リーダーでは往復の確認済みですが、実際のゲームでは未確認なので、まずコピーで試してください。 | 图片会转换为 Yu-Ris 的 .ycg（方法 1：BGRA 像素放入单个 zlib 块）。压缩选“更小”使用最强的 zlib 级别，选“无”使用最快的级别。已用本应用的 YCG 读取器做过往返测试，但尚未在真实游戏中测试，请先在副本上试用。 | 이미지를 Yu-Ris .ycg(방식 1: BGRA 픽셀을 zlib 블록 하나에 담음)로 만들어요. 압축 '작게'는 가장 강한 zlib 단계, '없음'은 가장 빠른 단계를 써요. 이 앱의 YCG 리더로 왕복 확인은 했지만 실제 게임에서는 확인하지 못했으니 먼저 복사본으로 시험해 보세요.
An image becomes a .pgd of the Softpal 'GE' kind (method 1: planes A, R, G, B behind an LZ stream, always 32-bit). Compression Smaller searches for repeats, None stores the planes as they are. This app only reads this PGD kind, so it is the only one written; engines that use another PGD kind need a different file. The result was tested both ways with this app's PGD reader, but not with a real game, so try it on a copy first. | 画像を Softpal の 'GE' 種別の .pgd（メソッド1: A、R、G、B プレーンを LZ ストリームに格納、常に32ビット）にします。圧縮「小さく」は繰り返しを探し、「なし」はプレーンをそのまま格納します。このアプリが読めるのはこの種別の PGD だけなので、書き出せるのもこれだけです。別の PGD 種別を使うエンジンには別のファイルが必要です。このアプリの PGD リーダーでは往復の確認済みですが、実際のゲームでは未確認なので、まずコピーで試してください。 | 图片会转换为 Softpal 'GE' 类型的 .pgd（方法 1：A、R、G、B 平面放在 LZ 流中，始终为 32 位）。压缩选“更小”会查找重复数据，选“无”则原样存储各平面。本应用只能读取这种 PGD，因此也只能写出这种；使用其他 PGD 类型的引擎需要不同的文件。已用本应用的 PGD 读取器做过往返测试，但尚未在真实游戏中测试，请先在副本上试用。 | 이미지를 Softpal 'GE' 종류의 .pgd(방식 1: A, R, G, B 평면을 LZ 스트림에 담음, 항상 32비트)로 만들어요. 압축 '작게'는 반복을 찾고, '없음'은 평면을 그대로 저장해요. 이 앱은 이 종류의 PGD만 읽을 수 있어서 쓸 수 있는 것도 이것뿐이에요. 다른 PGD 종류를 쓰는 엔진은 다른 파일이 필요해요. 이 앱의 PGD 리더로 왕복 확인은 했지만 실제 게임에서는 확인하지 못했으니 먼저 복사본으로 시험해 보세요.
An image becomes a Circus .crx (CRXG, zlib with a left-difference filter on every row): 24-bit, or 32-bit when it has transparency. Compression Smaller uses the strongest zlib level, None the fastest. The result was tested both ways with this app's CRX reader, but not with a real game, so try it on a copy first. | 画像を Circus の .crx（CRXG、各行に左差分フィルターをかけた zlib）にします。24ビット、透明部分があれば32ビットです。圧縮「小さく」は最も強い zlib レベル、「なし」は最速です。このアプリの CRX リーダーでは往復の確認済みですが、実際のゲームでは未確認なので、まずコピーで試してください。 | 图片会转换为 Circus 的 .crx（CRXG，每行使用左差分滤镜的 zlib）：24 位，含透明时为 32 位。压缩选“更小”使用最强的 zlib 级别，选“无”使用最快的级别。已用本应用的 CRX 读取器做过往返测试，但尚未在真实游戏中测试，请先在副本上试用。 | 이미지를 Circus .crx(CRXG, 각 행에 왼쪽 차분 필터를 적용한 zlib)로 만들어요. 24비트, 투명이 있으면 32비트예요. 압축 '작게'는 가장 강한 zlib 단계, '없음'은 가장 빠른 단계를 써요. 이 앱의 CRX 리더로 왕복 확인은 했지만 실제 게임에서는 확인하지 못했으니 먼저 복사본으로 시험해 보세요.
An image becomes a Majiro .rc8 that is a 256-level gray image (the brightness of each pixel), not compressed. The result was tested both ways with this app's RC8 reader, but not with a real game, so try it on a copy first. | 画像を Majiro の .rc8（各ピクセルの明るさによる256階調のグレー画像、非圧縮）にします。このアプリの RC8 リーダーでは往復の確認済みですが、実際のゲームでは未確認なので、まずコピーで試してください。 | 图片会转换为 Majiro 的 .rc8，内容为 256 级灰度图片（每个像素的亮度），未压缩。已用本应用的 RC8 读取器做过往返测试，但尚未在真实游戏中测试，请先在副本上试用。 | 이미지를 Majiro .rc8(각 픽셀의 밝기를 담은 256단계 회색 이미지, 비압축)로 만들어요. 이 앱의 RC8 리더로 왕복 확인은 했지만 실제 게임에서는 확인하지 못했으니 먼저 복사본으로 시험해 보세요.
Makes the alpha mask of an image as 'name_.rc8' (the file Majiro pairs with the RCT of the same name): each pixel stores 255 minus its opacity. Convert the same image to RCT too, keep both files together, and the sizes must match. The result was tested both ways with this app's RC8 and RCT readers, but not with a real game, so try it on a copy first. | 画像のアルファマスクを 'name_.rc8'（Majiro が同名の RCT と組み合わせるファイル）として作ります。各ピクセルには 255 から不透明度を引いた値が入ります。同じ画像を RCT にも変換し、2つのファイルを一緒に置いてください。サイズは一致している必要があります。このアプリの RC8 と RCT リーダーでは往復の確認済みですが、実際のゲームでは未確認なので、まずコピーで試してください。 | 会将图片的透明度蒙版生成为 'name_.rc8'（Majiro 与同名 RCT 配对使用的文件）：每个像素存储 255 减去不透明度的值。请把同一张图片也转换为 RCT，并将两个文件放在一起，尺寸必须一致。已用本应用的 RC8 和 RCT 读取器做过往返测试，但尚未在真实游戏中测试，请先在副本上试用。 | 이미지의 알파 마스크를 'name_.rc8'(Majiro가 같은 이름의 RCT와 짝지어 쓰는 파일)로 만들어요. 각 픽셀에는 255에서 불투명도를 뺀 값이 저장돼요. 같은 이미지를 RCT로도 변환해 두 파일을 함께 두세요. 크기가 같아야 해요. 이 앱의 RC8, RCT 리더로 왕복 확인은 했지만 실제 게임에서는 확인하지 못했으니 먼저 복사본으로 시험해 보세요.
Convert to Special Assets | 特殊アセットに変換 | 转换为特殊资源 | 특수 에셋으로 변환
After picking an engine in the Special Asset Converter there are two menus: "Convert to Basic Assets" (special assets become PNG, JPG, OGG or WAV, as before) and "Convert to Special Assets" (the reverse). Convert to Special Assets is available for Siglus (.g00 and .nwa), Majiro (.rct, gray .rc8 and the name_.rc8 alpha mask), Kirikiri (.tlg and .ovk), Adv32 Circus (.crx and .pgd), Artemis (.pgd), Yu-Ris (.ycg and .pgd), and BGI (.ovk). Pick the output format, then files or a folder like the other converters. For .g00, .pgd, .ycg and .crx there is a Compression choice (None = fast, Smaller = smaller files); audio has sample rate and mono choices. Other formats are written without compression so files are larger. The result was tested both ways with this app's readers but not with a real game, so try it on a copy. CatSystem 2, EntisGLS and NeXAS cannot be written yet. | 特殊アセットコンバーターでエンジンを選ぶと、2つのメニューが表示されます。「基本アセットに変換」（従来どおり、特殊アセットを PNG、JPG、OGG、WAV に変換）と「特殊アセットに変換」（その逆）です。特殊アセットへの変換は、Siglus（.g00 と .nwa）、Majiro（.rct、グレーの .rc8、name_.rc8 アルファマスク）、Kirikiri（.tlg と .ovk）、Adv32 Circus（.crx と .pgd）、Artemis（.pgd）、Yu-Ris（.ycg と .pgd）、BGI（.ovk）で利用できます。出力形式を選び、他のコンバーターと同じようにファイルまたはフォルダーを選びます。.g00、.pgd、.ycg、.crx には圧縮の選択（なし = 高速、小さく = ファイルが小さい）があり、音声にはサンプルレートとモノラルの選択があります。その他の形式は圧縮せずに書き出すため、ファイルは大きくなります。このアプリのリーダーでは往復の確認済みですが、実際のゲームでは未確認なので、コピーで試してください。CatSystem 2、EntisGLS、NeXAS はまだ書き出せません。 | 在特殊资源转换器中选择引擎后，会出现两个菜单：“转换为基础资源”（和以前一样，把特殊资源转换为 PNG、JPG、OGG 或 WAV）和“转换为特殊资源”（反向转换）。转换为特殊资源目前支持 Siglus（.g00 和 .nwa）、Majiro（.rct、灰度 .rc8 以及 name_.rc8 透明度蒙版）、Kirikiri（.tlg 和 .ovk）、Adv32 Circus（.crx 和 .pgd）、Artemis（.pgd）、Yu-Ris（.ycg 和 .pgd）以及 BGI（.ovk）。选择输出格式，然后像其他转换器一样选择文件或文件夹。.g00、.pgd、.ycg 和 .crx 有压缩选项（无 = 快速，更小 = 文件更小）；音频有采样率和单声道选项。其他格式不压缩，因此文件更大。已用本应用的读取器做过往返测试，但尚未在真实游戏中测试，请在副本上试用。CatSystem 2、EntisGLS 和 NeXAS 暂时无法写出。 | 특수 에셋 변환기에서 엔진을 고르면 메뉴가 두 개 나와요. '기본 에셋으로 변환'(예전처럼 특수 에셋을 PNG, JPG, OGG, WAV로 변환)과 '특수 에셋으로 변환'(그 반대)이에요. 특수 에셋으로 변환은 Siglus(.g00, .nwa), Majiro(.rct, 회색 .rc8, name_.rc8 알파 마스크), Kirikiri(.tlg, .ovk), Adv32 Circus(.crx, .pgd), Artemis(.pgd), Yu-Ris(.ycg, .pgd), BGI(.ovk)에서 쓸 수 있어요. 출력 형식을 고른 뒤 다른 변환기처럼 파일이나 폴더를 고르세요. .g00, .pgd, .ycg, .crx에는 압축 선택(없음 = 빠름, 작게 = 파일이 작아짐)이 있고, 오디오에는 샘플레이트와 모노 선택이 있어요. 나머지 형식은 압축 없이 쓰기 때문에 파일이 커요. 이 앱의 리더로 왕복 확인은 했지만 실제 게임에서는 확인하지 못했으니 복사본으로 시험해 보세요. CatSystem 2, EntisGLS, NeXAS는 아직 쓸 수 없어요.
"""

    val ALL = listOf(T20, T21, T22, T23, T24, T25)
}
