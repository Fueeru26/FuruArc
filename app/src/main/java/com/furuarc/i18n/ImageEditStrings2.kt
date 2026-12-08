package com.furuarc.i18n

/** Text added with the adjustments, effects, selection, assets, groups and masks of the Image Editor. */

val ImageEditStr.tAdjust get() = p("Atur", "Adjust", "調整", "调整", "조정")
val ImageEditStr.tEffects get() = p("Efek", "Effects", "エフェクト", "效果", "효과")
val ImageEditStr.tSelection get() = p("Seleksi", "Selection", "選択", "选区", "선택")
val ImageEditStr.tAssets get() = p("Aset", "Assets", "素材", "素材", "에셋")

val ImageEditStr.adjTabs get() = listOf(
    p("Cahaya", "Light", "明るさ", "光线", "밝기"), p("Warna", "Colour", "色", "色彩", "색상"), p("Detail", "Detail", "ディテール", "细节", "디테일"),
    p("Level", "Levels", "レベル", "色阶", "레벨"), p("Kurva", "Curves", "カーブ", "曲线", "커브"), "HSL",
    p("Keseimbangan", "Balance", "カラーバランス", "色彩平衡", "색상 균형"),
)
val ImageEditStr.brightness get() = p("Kecerahan", "Brightness", "明るさ", "亮度", "밝기")
val ImageEditStr.contrast get() = p("Kontras", "Contrast", "コントラスト", "对比度", "대비")
val ImageEditStr.exposure get() = p("Eksposur", "Exposure", "露出", "曝光", "노출")
val ImageEditStr.highlights get() = p("Sorotan", "Highlights", "ハイライト", "高光", "하이라이트")
val ImageEditStr.shadowsAdj get() = p("Bayangan", "Shadows", "シャドウ", "阴影", "그림자")
val ImageEditStr.fadeAdj get() = p("Pudar", "Fade", "フェード", "褪色", "페이드")
val ImageEditStr.saturation get() = p("Saturasi", "Saturation", "彩度", "饱和度", "채도")
val ImageEditStr.vibrance get() = p("Vibrance", "Vibrance", "自然な彩度", "自然饱和度", "생동감")
val ImageEditStr.temperature get() = p("Suhu warna", "Temperature", "色温度", "色温", "색온도")
val ImageEditStr.tint get() = p("Tint", "Tint", "色合い", "色调", "색조")
val ImageEditStr.hueAdj get() = p("Hue", "Hue", "色相", "色相", "색상")
val ImageEditStr.sharpness get() = p("Ketajaman", "Sharpness", "シャープ", "锐度", "선명도")
val ImageEditStr.clarity get() = p("Kejernihan", "Clarity", "明瞭度", "清晰度", "명료도")
val ImageEditStr.vignette get() = p("Vinyet", "Vignette", "周辺光量", "暗角", "비네트")
val ImageEditStr.inBlack get() = p("Input hitam", "Input black", "入力 黒", "输入黑场", "입력 검정")
val ImageEditStr.inWhite get() = p("Input putih", "Input white", "入力 白", "输入白场", "입력 흰색")
val ImageEditStr.gammaAdj get() = p("Gamma", "Gamma", "ガンマ", "伽马", "감마")
val ImageEditStr.outBlack get() = p("Output hitam", "Output black", "出力 黒", "输出黑场", "출력 검정")
val ImageEditStr.outWhite get() = p("Output putih", "Output white", "出力 白", "输出白场", "출력 흰색")
val ImageEditStr.curveChannels get() = listOf("RGB", p("Merah", "Red", "赤", "红", "빨강"), p("Hijau", "Green", "緑", "绿", "초록"), p("Biru", "Blue", "青", "蓝", "파랑"))
val ImageEditStr.curveReset get() = p("Reset kurva", "Reset curve", "カーブをリセット", "重置曲线", "커브 초기화")
val ImageEditStr.curveHint get() = p("Ketuk untuk menambah titik, seret untuk menggeser, ketuk dua kali titik untuk menghapus.", "Tap to add a point, drag to move it, double-tap a point to remove it.", "タップで点を追加、ドラッグで移動、点をダブルタップで削除します。", "点按添加控制点，拖动移动，双击控制点删除。", "탭하여 점을 추가하고, 드래그하여 이동하고, 점을 두 번 탭하여 삭제합니다.")
val ImageEditStr.bandNames get() = listOf(
    p("Merah", "Red", "赤", "红", "빨강"), p("Oranye", "Orange", "オレンジ", "橙", "주황"), p("Kuning", "Yellow", "黄", "黄", "노랑"), p("Hijau", "Green", "緑", "绿", "초록"),
    p("Aqua", "Aqua", "水色", "青绿", "아쿠아"), p("Biru", "Blue", "青", "蓝", "파랑"), p("Ungu", "Purple", "紫", "紫", "보라"), p("Magenta", "Magenta", "マゼンタ", "品红", "마젠타"),
)
val ImageEditStr.hslNames get() = listOf(hueAdj, saturation, p("Luminansi", "Luminance", "輝度", "明度", "명도"))
val ImageEditStr.toneNames get() = listOf(shadowsAdj, p("Tengah", "Midtones", "中間調", "中间调", "중간 톤"), highlights)
val ImageEditStr.balNames get() = listOf(p("Cyan – Merah", "Cyan – Red", "シアン – レッド", "青 – 红", "시안 – 빨강"), p("Magenta – Hijau", "Magenta – Green", "マゼンタ – グリーン", "品红 – 绿", "마젠타 – 초록"), p("Kuning – Biru", "Yellow – Blue", "イエロー – ブルー", "黄 – 蓝", "노랑 – 파랑"))
val ImageEditStr.beforeAfter get() = p("Tahan: lihat sebelum", "Hold: see before", "押している間：変更前", "按住：查看原图", "누르는 동안: 원본 보기")
val ImageEditStr.resetFx get() = p("Reset", "Reset", "リセット", "重置", "초기화")
val ImageEditStr.adjNeedBitmap get() = p("Penyesuaian dan efek bekerja pada lapisan gambar atau gambar-coretan. Pilih lapisan seperti itu, atau gabungkan semua lapisan lebih dulu.", "Adjustments and effects work on image or drawing layers. Select such a layer, or flatten everything first.", "調整とエフェクトは画像レイヤーまたは描画レイヤーに使えます。そのレイヤーを選ぶか、先に全体を統合してください。", "调整和效果适用于图片或绘图图层。请选择此类图层，或先合并所有图层。", "조정과 효과는 이미지 또는 그리기 레이어에서 작동합니다. 해당 레이어를 선택하거나 먼저 모두 병합하세요.")
val ImageEditStr.intensity get() = p("Intensitas", "Intensity", "強さ", "强度", "강도")
val ImageEditStr.filterGroups get() = listOf(
    p("Dasar", "Basic", "基本", "基础", "기본"), p("Potret", "Portrait", "ポートレート", "人像", "인물"), p("Film", "Film", "フィルム", "胶片", "필름"),
    p("Artistik", "Artistic", "アート", "艺术", "아티스틱"), p("Blur", "Blur", "ぼかし", "模糊", "흐림"), p("Detail", "Detail", "ディテール", "细节", "디테일"),
)
val ImageEditStr.filterNames get() = listOf(
    p("Asli", "Original", "オリジナル", "原图", "원본"), p("Hitam putih", "B&W", "白黒", "黑白", "흑백"), "Sepia", p("Hangat", "Warm", "暖色", "暖色", "따뜻함"), p("Dingin", "Cool", "寒色", "冷色", "차가움"),
    p("Lembut", "Soft", "ソフト", "柔和", "부드럽게"), p("Glow", "Glow", "グロー", "光晕", "글로우"), p("Natural", "Natural", "ナチュラル", "自然", "내추럴"),
    p("Grain", "Grain", "グレイン", "颗粒", "그레인"), "Vintage", p("Pudar", "Fade", "フェード", "褪色", "페이드"),
    p("Sketsa", "Sketch", "スケッチ", "素描", "스케치"), "Posterize", "Cartoon",
    "Gaussian", "Motion", "Radial",
    p("Pertajam", "Sharpen", "シャープ", "锐化", "선명하게"), p("Kejernihan", "Clarity", "明瞭度", "清晰度", "명료도"),
)
val ImageEditStr.presets get() = p("Preset saya", "My presets", "マイプリセット", "我的预设", "내 프리셋")
val ImageEditStr.savePreset get() = p("Simpan preset", "Save preset", "プリセットを保存", "保存预设", "프리셋 저장")
val ImageEditStr.deletePreset get() = p("Hapus preset", "Delete preset", "プリセットを削除", "删除预设", "프리셋 삭제")
val ImageEditStr.presetName get() = p("Nama preset", "Preset name", "プリセット名", "预设名称", "프리셋 이름")
val ImageEditStr.noPresets get() = p("Belum ada preset. Atur gambar lalu simpan.", "No presets yet. Adjust the picture and save it.", "プリセットはまだありません。調整してから保存してください。", "还没有预设。调整后保存即可。", "프리셋이 없습니다. 조정한 후 저장하세요.")

// ---- selection ----
val ImageEditStr.selShapes get() = listOf(p("Persegi", "Rectangle", "四角形", "矩形", "사각형"), p("Elips", "Ellipse", "楕円", "椭圆", "타원"), "Lasso")
val ImageEditStr.selModes get() = listOf(p("Baru", "New", "新規", "新建", "새로"), p("Tambah", "Add", "追加", "添加", "추가"), p("Kurangi", "Subtract", "削除", "减去", "빼기"))
val ImageEditStr.selAll get() = p("Pilih semua", "Select all", "すべて選択", "全选", "모두 선택")
val ImageEditStr.selNone get() = p("Batal pilih", "Deselect", "選択解除", "取消选择", "선택 해제")
val ImageEditStr.selInvert get() = p("Balik", "Invert", "反転", "反选", "반전")
val ImageEditStr.selGrow get() = p("Perluas", "Expand", "拡張", "扩展", "확장")
val ImageEditStr.selShrink get() = p("Kecilkan", "Contract", "縮小", "收缩", "축소")
val ImageEditStr.selFeather get() = p("Haluskan tepi", "Feather", "ぼかし", "羽化", "페더")
val ImageEditStr.copyL get() = p("Salin", "Copy", "コピー", "复制", "복사")
val ImageEditStr.cutL get() = p("Potong", "Cut", "切り取り", "剪切", "잘라내기")
val ImageEditStr.pasteL get() = p("Tempel", "Paste", "貼り付け", "粘贴", "붙여넣기")
val ImageEditStr.fillSel get() = p("Isi warna", "Fill", "塗りつぶし", "填充", "채우기")
val ImageEditStr.deleteSel get() = p("Hapus isi", "Clear", "消去", "清除", "지우기")
val ImageEditStr.selToMask get() = p("Jadikan mask", "To mask", "マスクにする", "转为蒙版", "마스크로")
val ImageEditStr.selHint get() = p("Seret di kanvas untuk membuat seleksi. Kuas hanya melukis di dalam seleksi; salin, potong, dan isi bekerja pada lapisan terpilih.", "Drag on the canvas to make a selection. Brushes only paint inside it; copy, cut and fill work on the selected layer.", "キャンバスをドラッグして選択範囲を作ります。ブラシは選択範囲内だけに描画し、コピー・切り取り・塗りつぶしは選択中のレイヤーに作用します。", "在画布上拖动创建选区。画笔只在选区内绘制；复制、剪切和填充作用于当前图层。", "캔버스를 드래그하여 선택 영역을 만듭니다. 브러시는 선택 영역 안에서만 칠하며, 복사·잘라내기·채우기는 선택한 레이어에 적용됩니다.")
val ImageEditStr.selNeedBitmap get() = p("Pilih lapisan gambar atau coretan.", "Select an image or drawing layer.", "画像または描画レイヤーを選んでください。", "请选择图片或绘图图层。", "이미지 또는 그리기 레이어를 선택하세요.")
val ImageEditStr.clipEmpty get() = p("Papan klip kosong.", "The clipboard is empty.", "クリップボードが空です。", "剪贴板为空。", "클립보드가 비어 있습니다.")
val ImageEditStr.noSelection get() = p("Tidak ada seleksi.", "Nothing is selected.", "選択範囲がありません。", "没有选区。", "선택 영역이 없습니다.")

// ---- assets ----
val ImageEditStr.assetTabs get() = listOf(
    p("Stiker", "Stickers", "ステッカー", "贴纸", "스티커"), p("Bingkai", "Frames", "フレーム", "边框", "프레임"), p("Pola", "Patterns", "パターン", "图案", "패턴"),
    p("Gradasi", "Gradients", "グラデーション", "渐变", "그라데이션"), p("Milikku", "Mine", "マイ素材", "我的", "내 에셋"), p("Favorit", "Favourites", "お気に入り", "收藏", "즐겨찾기"),
)
val ImageEditStr.emojiCats get() = listOf(
    p("Wajah", "Faces", "顔", "表情", "얼굴"), p("Hati", "Love", "ハート", "爱心", "하트"), p("Alam", "Nature", "自然", "自然", "자연"), p("Benda", "Objects", "物", "物品", "사물"), p("Tanda", "Marks", "記号", "标记", "표시"),
)
val ImageEditStr.frameNames get() = listOf(
    p("Sederhana", "Simple", "シンプル", "简约", "심플"), p("Bulat sudut", "Rounded", "角丸", "圆角", "둥근"), p("Tebal", "Thick", "太め", "粗边", "두꺼운"),
    p("Lingkaran", "Circle", "円", "圆形", "원"), p("Segi enam", "Hexagon", "六角形", "六边形", "육각형"), p("Ganda", "Double", "二重", "双线", "이중"),
)
val ImageEditStr.patternNames get() = listOf(
    p("Garis miring", "Stripes", "斜線", "斜纹", "사선"), p("Titik", "Dots", "ドット", "圆点", "점"), p("Kisi", "Grid", "グリッド", "网格", "격자"), p("Papan catur", "Checker", "市松", "棋盘", "체크"),
    p("Garis", "Lines", "ライン", "横线", "줄"), p("Gelombang", "Waves", "波", "波浪", "물결"), p("Noise", "Noise", "ノイズ", "噪点", "노이즈"), p("Kertas", "Paper", "紙", "纸张", "종이"),
)
val ImageEditStr.addGradientBtn get() = p("Tambah lapisan gradasi", "Add gradient layer", "グラデーションレイヤーを追加", "添加渐变图层", "그라데이션 레이어 추가")
val ImageEditStr.importAsset get() = p("Impor gambar", "Import image", "画像を取り込む", "导入图片", "이미지 가져오기")
val ImageEditStr.noAssets get() = p("Belum ada aset. Impor gambar (PNG transparan paling bagus).", "No assets yet. Import images (transparent PNGs work best).", "素材はまだありません。画像を取り込んでください（透過PNGが最適です）。", "还没有素材。请导入图片（透明PNG效果最佳）。", "에셋이 없습니다. 이미지를 가져오세요 (투명 PNG가 가장 좋습니다).")
val ImageEditStr.assetHint get() = p("Ketuk untuk menambah ke kanvas. Tekan lama untuk favorit; di tab Milikku tekan lama untuk menghapus lewat menu.", "Tap to add to the canvas. Long-press to favourite; in Mine the menu next to it deletes.", "タップでキャンバスに追加。長押しでお気に入り。", "点按添加到画布，长按收藏。", "탭하여 캔버스에 추가합니다. 길게 누르면 즐겨찾기.")
val ImageEditStr.deleteAsset get() = p("Hapus aset", "Delete asset", "素材を削除", "删除素材", "에셋 삭제")
val ImageEditStr.layerSticker get() = p("Stiker", "Sticker", "ステッカー", "贴纸", "스티커")
val ImageEditStr.layerFrame get() = p("Bingkai", "Frame", "フレーム", "边框", "프레임")
val ImageEditStr.layerPattern get() = p("Pola", "Pattern", "パターン", "图案", "패턴")
val ImageEditStr.layerGradient get() = p("Gradasi", "Gradient", "グラデーション", "渐变", "그라데이션")
val ImageEditStr.layerGroup get() = p("Grup", "Group", "グループ", "编组", "그룹")
val ImageEditStr.layerPasted get() = p("Tempelan", "Pasted", "貼り付け", "粘贴", "붙여넣기")
val ImageEditStr.layerCollage get() = p("Foto", "Photo", "写真", "照片", "사진")

// ---- gradient / layers ----
val ImageEditStr.gradKinds get() = listOf(p("Warna polos", "Solid", "単色", "纯色", "단색"), p("Linear", "Linear", "線形", "线性", "선형"), p("Radial", "Radial", "放射", "径向", "방사형"))
val ImageEditStr.color2 get() = p("Warna kedua", "Second colour", "2色目", "第二颜色", "두 번째 색")
val ImageEditStr.groupBtn get() = p("Buat grup", "New group", "グループ作成", "新建组", "새 그룹")
val ImageEditStr.ungroupBtn get() = p("Bubar grup", "Ungroup", "グループ解除", "取消编组", "그룹 해제")
val ImageEditStr.addMask get() = p("Tambah mask", "Add mask", "マスク追加", "添加蒙版", "마스크 추가")
val ImageEditStr.delMask get() = p("Hapus mask", "Delete mask", "マスク削除", "删除蒙版", "마스크 삭제")
val ImageEditStr.maskOnL get() = p("Mask aktif", "Mask on", "マスク有効", "启用蒙版", "마스크 켜기")
val ImageEditStr.maskPaint get() = p("Lukis mask", "Paint mask", "マスクを描く", "绘制蒙版", "마스크 칠하기")
val ImageEditStr.maskReveal get() = p("Tampilkan", "Reveal", "表示", "显示", "표시")
val ImageEditStr.maskHide get() = p("Sembunyikan", "Hide", "非表示", "隐藏", "숨기기")
val ImageEditStr.maskHint get() = p("Mode mask aktif: kuas melukis pada mask lapisan (putih = tampil, hitam = tersembunyi).", "Mask mode: the brush paints on the layer mask (reveal or hide).", "マスクモード：ブラシでレイヤーマスクに描きます。", "蒙版模式：画笔在图层蒙版上绘制。", "마스크 모드: 브러시가 레이어 마스크에 칠합니다.")
val ImageEditStr.clipToBelow get() = p("Clipping mask", "Clipping mask", "クリッピングマスク", "剪贴蒙版", "클리핑 마스크")
val ImageEditStr.alphaLockL get() = p("Kunci transparansi", "Alpha lock", "透明部分をロック", "锁定透明度", "알파 잠금")
val ImageEditStr.multiSel get() = p("Pilih banyak", "Multi-select", "複数選択", "多选", "다중 선택")
val ImageEditStr.distH get() = p("Sebar horizontal", "Distribute H", "横に分布", "水平分布", "가로 분배")
val ImageEditStr.distV get() = p("Sebar vertikal", "Distribute V", "縦に分布", "垂直分布", "세로 분배")
val ImageEditStr.multiHint get() = p("Centang beberapa lapisan lalu rata, sebar, atau buat grup.", "Tick several layers, then align, distribute or group them.", "複数のレイヤーにチェックして、整列・分布・グループ化します。", "勾选多个图层后可对齐、分布或编组。", "여러 레이어를 선택한 후 정렬, 분배 또는 그룹화하세요.")
val ImageEditStr.expandL get() = p("Buka", "Expand", "展開", "展开", "펼치기")

// ---- retouch / brush ----
val ImageEditStr.pressureL get() = p("Tekanan stylus", "Stylus pressure", "筆圧", "压感", "필압")
val ImageEditStr.setSource get() = p("Atur sumber", "Set source", "コピー元を指定", "设置源点", "원본 지정")
val ImageEditStr.sourceSet get() = p("Ketuk kanvas untuk menentukan titik sumber.", "Tap the canvas to pick the source point.", "キャンバスをタップしてコピー元を指定します。", "点按画布选择源点。", "캔버스를 탭하여 원본 지점을 지정하세요.")
val ImageEditStr.alignedL get() = p("Sumber ikut bergerak", "Aligned", "位置を保つ", "对齐", "정렬")
val ImageEditStr.retouchNeed get() = p("Alat retouch hanya bekerja pada lapisan gambar atau coretan.", "Retouch brushes only work on image or drawing layers.", "レタッチブラシは画像・描画レイヤーでのみ使えます。", "修饰画笔仅适用于图片或绘图图层。", "리터치 브러시는 이미지 또는 그리기 레이어에서만 작동합니다.")

// ---- more / settings / share ----
val ImageEditStr.settings get() = p("Pengaturan editor", "Editor settings", "エディタ設定", "编辑器设置", "편집기 설정")
val ImageEditStr.share get() = p("Bagikan", "Share", "共有", "分享", "공유")
val ImageEditStr.exportProject get() = p("Ekspor proyek (.zip)", "Export project (.zip)", "プロジェクトを書き出す (.zip)", "导出项目 (.zip)", "프로젝트 내보내기 (.zip)")
val ImageEditStr.importProject get() = p("Impor proyek (.zip)", "Import project (.zip)", "プロジェクトを取り込む (.zip)", "导入项目 (.zip)", "프로젝트 가져오기 (.zip)")
val ImageEditStr.projectImported get() = p("Proyek diimpor", "Project imported", "プロジェクトを取り込みました", "项目已导入", "프로젝트를 가져왔습니다")
val ImageEditStr.projectBad get() = p("Berkas bukan proyek Editor Gambar", "Not an Image Editor project", "画像エディタのプロジェクトではありません", "不是图片编辑器项目", "이미지 편집기 프로젝트가 아닙니다")
val ImageEditStr.camera get() = p("Kamera", "Camera", "カメラ", "相机", "카메라")
val ImageEditStr.collage get() = p("Kolase", "Collage", "コラージュ", "拼贴", "콜라주")
val ImageEditStr.defFormat get() = p("Format ekspor bawaan", "Default export format", "既定の書き出し形式", "默认导出格式", "기본 내보내기 형식")
val ImageEditStr.defQuality get() = p("Kualitas ekspor bawaan", "Default export quality", "既定の書き出し品質", "默认导出质量", "기본 내보내기 품질")
val ImageEditStr.clearCache get() = p("Bersihkan cache efek", "Clear effect cache", "エフェクトのキャッシュを消去", "清除效果缓存", "효과 캐시 지우기")
val ImageEditStr.cacheCleared get() = p("Cache dibersihkan", "Cache cleared", "キャッシュを消去しました", "缓存已清除", "캐시를 지웠습니다")
val ImageEditStr.licenses get() = p("Lisensi", "Licences", "ライセンス", "许可", "라이선스")
val ImageEditStr.licenseText get() = p("Editor Gambar memakai API grafis Android dan Jetpack Compose (Apache License 2.0). Tidak ada pustaka gambar pihak ketiga.", "The Image Editor uses the Android graphics APIs and Jetpack Compose (Apache License 2.0). No third-party image libraries are used.", "画像エディタはAndroidのグラフィックAPIとJetpack Compose（Apache License 2.0）を使用しています。サードパーティの画像ライブラリは使っていません。", "图片编辑器使用 Android 图形 API 和 Jetpack Compose（Apache License 2.0），未使用任何第三方图像库。", "이미지 편집기는 Android 그래픽 API와 Jetpack Compose(Apache License 2.0)를 사용하며 서드파티 이미지 라이브러리는 사용하지 않습니다.")
val ImageEditStr.noMore get() = p("Tutup", "Close", "閉じる", "关闭", "닫기")
val ImageEditStr.stylusHint get() = p("Tekanan stylus mengubah ukuran dan kepekatan kuas bila perangkat mendukung.", "Stylus pressure changes brush size and opacity when the device supports it.", "対応する端末ではペンの筆圧でブラシのサイズと濃度が変わります。", "设备支持时，压感会改变画笔大小和浓度。", "기기가 지원하면 펜 압력으로 브러시 크기와 농도가 바뀝니다.")

// ---- collage ----
val ImageEditStr.collageTitle get() = p("Buat kolase", "Make a collage", "コラージュを作る", "制作拼贴", "콜라주 만들기")
val ImageEditStr.collageTemplates get() = listOf(
    p("2 berdampingan", "2 side by side", "横2枚", "左右2张", "가로 2장"), p("2 bertumpuk", "2 stacked", "縦2枚", "上下2张", "세로 2장"),
    p("4 kotak", "4 grid", "4分割", "四宫格", "4분할"), p("1 besar + 2", "1 big + 2", "大1＋小2", "1大+2小", "큰 1 + 작은 2"),
)
val ImageEditStr.collageSpacing get() = p("Jarak", "Spacing", "余白", "间距", "간격")
val ImageEditStr.collagePick get() = p("Pilih foto", "Choose photos", "写真を選ぶ", "选择照片", "사진 선택")
val ImageEditStr.collageNeed get() = p("Pilih foto sesuai jumlah kotak (boleh lebih sedikit; kotak sisa dibiarkan kosong).", "Choose photos for the cells (fewer is fine; the rest stay empty).", "枠の数だけ写真を選びます（少なくても構いません）。", "按格子数选择照片（可以更少，其余留空）。", "칸 수만큼 사진을 선택하세요 (적어도 괜찮습니다).")

val ImageEditStr.outOfGroup get() = p("Keluarkan dari grup", "Move out of group", "グループから出す", "移出编组", "그룹에서 꺼내기")
val ImageEditStr.hslBand get() = p("Warna", "Colour band", "色の範囲", "色段", "색 범위")
val ImageEditStr.deleteMode get() = p("Mode hapus", "Delete mode", "削除モード", "删除模式", "삭제 모드")
