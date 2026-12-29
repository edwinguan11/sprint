/* 衝刺 — 中五第一學期考試溫習計劃（2026–2027）
   Data transcribed from the PDF plan. pts = 5 * round((10 + min*0.4)/5). */
window.PLAN = {
  title: "中五第一學期考試衝刺",
  examStart: "2027-01-08T08:30:00+08:00",
  dailyGoal: 120,
  stages: [
    { id: 1, from: "2026-12-18", to: "2026-12-22", name: "第一階段 · 出發前伏案衝刺", note: "離港前完成所有要畫圖、手寫程式及 T 字帳嘅課題，準備好離線溫習包。",
      slots: { core: "時段一 · 核心伏案", side: "時段二 · 副科重點", prep: "時段三 · 準備短練" } },
    { id: 2, from: "2026-12-23", to: "2026-12-28", name: "第二階段 · 上海交流團", note: "每日只做 30–45 分鐘流動記憶（主攻中文 9 篇）＋ 30 分鐘晚間輕量總結。",
      slots: { travel: "車程 · 離線流動記憶", evening: "晚間 · 輕量回想總結" } },
    { id: 3, from: "2026-12-29", to: "2027-01-03", name: "第三階段 · 返港衝刺（假期 · 全日）", note: "12/30–1/3 放假：每日 5 格（09:00 數學 → 11:00 第二科 → 14:00 主攻 → 15:45 短練 → 20:30 中文 9 篇回想）。公社唔溫、BAFS 延到 1/14 之後；省落嘅時間全部搬去中文同數學。",
      slots: { core: "09:00–10:30 · 核心（數學）", side: "11:00–12:00 · 第二科", mid: "14:00–15:30 · 下午主攻", keep: "15:45–16:30 · 短練", eve: "20:30–21:15 · 晚間回想（合書）", prep: "晚上 · 準備" } },
    { id: 4, from: "2027-01-04", to: "2027-01-07", name: "第四階段 · 返學日衝刺（放學後）", note: "1/4–1/7 返學：17:00 數學 60 分 → 19:00 中文／英文 60 分 → 20:30 中文 9 篇回想 45 分；22:30 上床。1/7 考前一晚全部輕量。",
      slots: { side: "17:00–18:00 · 放學返嚟：數學（先做最硬）", mid: "19:00–20:00 · 晚飯後：第二科", eve: "20:30–21:15 · 晚間回想（中文 9 篇）", prep: "晚上 · 準備" } },
    { id: 5, from: "2027-01-08", to: "2027-01-20", name: "第五階段 · 考試週應戰", note: "公社唔溫（直接考）；BAFS 1/20 最尾，1/14 之後先全力。1/14–1/17 空檔分配：BAFS ＋ 英文口試（1/18）＋ 英文卷一（1/19）。",
      slots: { after: "考後／下午 · 休息夠先做（約 14:30 起）", prep: "晚上 · 早睡準備（22:30 上床）" } }
  ],
  exams: [
    { date: "2027-01-08", name: "數學 卷一及卷二", time: "8:30–11:45", room: "", note: "卷一 8:30–10:00，卷二 10:30–11:45，中間休 30 分鐘" },
    { date: "2027-01-11", name: "中國語文 卷一及卷二", time: "8:30–12:45", room: "", note: "卷一 8:30–10:00，卷二 10:30–12:45（2 小時 15 分長寫作）" },
    { date: "2027-01-12", name: "英國語文 卷三（聆聽及綜合）", time: "8:30–10:45", room: "# 試場待確認", note: "查閱通告背頁確認 # 之試場安排" },
    { date: "2027-01-14", name: "英國語文 卷二（寫作）＋ ICT（X1）", time: "8:30–10:30／11:00–13:00", room: "604", note: "連續應考，只隔 30 分鐘；帶水及小食" },
    { date: "2027-01-18", name: "公民與社會發展 ＋ 英文卷四（口試）", time: "8:30–9:50／11:30", room: "", note: "中間 1 小時 40 分空檔熱身" },
    { date: "2027-01-19", name: "英國語文 卷一（閱讀）", time: "8:30–10:00", room: "", note: "" },
    { date: "2027-01-20", name: "BAFS", time: "8:30–10:30", room: "605", note: "壓軸最後一科" }
  ],
  tips: [
    { k: "回想", t: "主動回想", b: "合上書，用白紙寫低記得嘅重點，再對答案。自己講得出，先算入腦。" },
    { k: "間隔", t: "間隔重複", b: "隔 1 日、3 日、7 日再回想一次。做完任務揀「生疏」或「普通」，App 會自動排複習。" },
    { k: "交錯", t: "交錯練習", b: "同一節輪替 2–3 科，唔好一科連做 3 個鐘。腦會記得更牢，亦冇咁悶。" },
    { k: "計時", t: "計時做卷", b: "用真考試時間做 past paper，計時器一響即停筆，未做完都照對答案。" },
    { k: "錯題", t: "錯題簿", b: "只記低級失誤：不等號轉向、邊界線實／虛線、漏寫幾何理由。1 月 6–7 日只睇呢本。" },
    { k: "費曼", t: "費曼技巧", b: "用 60 秒向空氣解釋一個概念。講到卡住，就係你未明嗰一點。" },
    { k: "番茄", t: "番茄工作法", b: "25 分鐘專注、5 分鐘起身。4 個番茄後休 20 分鐘，唔好一路坐。" },
    { k: "睡眠", t: "睡眠鞏固", b: "睡前 15 分鐘回想今日 3 個重點，然後早睡。通宵溫書係最貴嘅假勤力。" },
    { k: "考前", t: "最後兩日唔開新嘢", b: "只重溫框架、公式表、錯題簿。開新課題只會打亂信心。" }
  ],
  days: [
    /* ── 第一階段 12/18–12/22 ── */
    { date: "2026-12-18", stage: 1, exams: [], tasks: [
      { id: "d1218a", slot: "core", sub: "math", min: 90, pts: 45, title: "數學：5A Ch.3 不等式及 Ch.4 線性規劃（繪畫邊界線及可行區域）" },
      { id: "d1218b", slot: "side", sub: "bafs", min: 60, pts: 35, title: "BAFS：折舊（直線法、餘額遞減法、資產處置 T 字帳）" },
      { id: "d1218c", slot: "prep", sub: "prep", min: 30, pts: 20, title: "測試校內中文網 bmkc-chi.pages.dev 是否齊備 9 篇及測驗" }
    ]},
    { date: "2026-12-19", stage: 1, exams: [], tasks: [
      { id: "d1219a", slot: "core", sub: "math", min: 90, pts: 45, title: "數學：5A Ch.4 文字題與頂點最佳化 ＋ Ch.1 圓的基本性質" },
      { id: "d1219b", slot: "side", sub: "ict", min: 60, pts: 35, title: "ICT：D1–D2（IPO、流程圖、紙上手寫偽代碼）" },
      { id: "d1219c", slot: "prep", sub: "bafs", min: 30, pts: 20, title: "BAFS：存貨 NRV 估值 ＋ 加成與毛利率換算" }
    ]},
    { date: "2026-12-20", stage: 1, exams: [], tasks: [
      { id: "d1220a", slot: "core", sub: "math", min: 90, pts: 45, title: "數學：5A Ch.2 圓的切線 ＋ 初中（指數、主項變換、因式分解）" },
      { id: "d1220b", slot: "side", sub: "ict", min: 60, pts: 35, title: "ICT：D3–D4（迴圈、陣列、避免 off-by-one 索引錯誤）" },
      { id: "d1220c", slot: "prep", sub: "eng", min: 30, pts: 20, title: "英文：卷二 Part B speech 格式與修辭溫習" }
    ]},
    { date: "2026-12-21", stage: 1, exams: [], tasks: [
      { id: "d1221a", slot: "core", sub: "math", min: 90, pts: 45, title: "數學：4A Ch.5 續多項式（餘式及因式定理）" },
      { id: "d1221b", slot: "side", sub: "bafs", min: 60, pts: 35, title: "BAFS：損益表調整（銷貨成本、應計／預付、處置盈虧）" },
      { id: "d1221c", slot: "prep", sub: "prep", min: 30, pts: 20, title: "打包離線包：截圖／PDF 儲存 9 篇中文、ICT B1–B3 及 BAFS 公式至 iPad" }
    ]},
    { date: "2026-12-22", stage: 1, exams: [], tasks: [
      { id: "d1222a", slot: "core", sub: "math", min: 90, pts: 45, title: "數學：4B Ch.9 變分（正／反／聯／部分變）" },
      { id: "d1222b", slot: "side", sub: "ict", min: 60, pts: 35, title: "ICT：D5–D6（追蹤表、除錯、人手模擬執行程式碼）" },
      { id: "d1222c", slot: "prep", sub: "prep", min: 30, pts: 20, title: "叉滿 iPad／尿袋，開飛航模式實測離線檔" }
    ]},
    /* ── 第二階段 12/23–12/28 上海 ── */
    { date: "2026-12-23", stage: 2, exams: [], tasks: [
      { id: "d1223a", slot: "travel", sub: "chi", min: 40, pts: 25, title: "中文：甲組 #1《論語·論仁論孝論君子》（名句及語譯）" },
      { id: "d1223b", slot: "evening", sub: "ict", min: 30, pts: 20, title: "ICT：B1 理論閃卡（機器架構、CPU、記憶體）" }
    ]},
    { date: "2026-12-24", stage: 2, exams: [], tasks: [
      { id: "d1224a", slot: "travel", sub: "chi", min: 40, pts: 25, title: "中文：甲組 #2《孟子·魚我所欲也》＋ #3《勸學》" },
      { id: "d1224b", slot: "evening", sub: "ict", min: 30, pts: 20, title: "ICT：B2 閃卡（＋10m 英文口試連接語句）" }
    ]},
    { date: "2026-12-25", stage: 2, exams: [], tasks: [
      { id: "d1225a", slot: "travel", sub: "chi", min: 40, pts: 25, title: "中文：丙組三詩《山居秋暝》、《月下獨酌》、《登樓》（意象與情感）" },
      { id: "d1225b", slot: "evening", sub: "chi", min: 30, pts: 20, title: "輕量快測三首詩主旨與抒情手法，早點休息" }
    ]},
    { date: "2026-12-26", stage: 2, exams: [], tasks: [
      { id: "d1226a", slot: "travel", sub: "chi", min: 40, pts: 25, title: "中文：乙組 #1《師說》＋ #2《岳陽樓記》" },
      { id: "d1226b", slot: "evening", sub: "ict", min: 30, pts: 20, title: "ICT：B3 閃卡（系統軟件、OS）＋ 重溫不熟術語" }
    ]},
    { date: "2026-12-27", stage: 2, exams: [], tasks: [
      { id: "d1227a", slot: "travel", sub: "chi", min: 40, pts: 25, title: "中文：乙組 #3《廉頗藺相如列傳》＋ 單元六論證手法" },
      { id: "d1227b", slot: "evening", sub: "bafs", min: 30, pts: 20, title: "BAFS 心算自測：折舊公式、NRV、加成 vs 毛利率、合夥分配帳格式" }
    ]},
    { date: "2026-12-28", stage: 2, exams: [], tasks: [
      { id: "d1228a", slot: "travel", sub: "chi", min: 40, pts: 25, title: "中文：9 篇指定篇章總快測，標記遺忘語譯" },
      { id: "d1228b", slot: "evening", sub: "prep", min: 30, pts: 20, title: "休息收拾，睡前 15m 略讀數學圓定理及三角公式表" }
    ]},
    /* ── 第三階段 12/29–1/3（假期・全日）｜第四階段 1/4–1/7（返學）｜第五階段 1/8–1/20（考試週：公社唔溫、BAFS 延後） ── */
    { date: "2026-12-29", stage: 3, exams: [], tasks: [] },
    { date: "2026-12-30", stage: 3, exams: [], tasks: [
      { id: "d1230a", slot: "core", sub: "math", min: 90, pts: 45, title: "數學：4B Ch.10 續三角（2D／3D、正餘弦定理、方位角）", detail: "新課題，由基本例題慢慢砌；如果老師講明唔考就轉做錯題簿最弱課題。" },
      { id: "d1230b", slot: "side", sub: "chi", min: 60, pts: 35, title: "中文：《論語·論仁論孝論君子》＋《魚我所欲也》（睇語譯 → 合書講一次）", detail: "補回上海期間欠落嘅 9 篇。" },
      { id: "d1230c", slot: "mid", sub: "ict", min: 90, pts: 45, title: "ICT：D1–D2（IPO、流程圖、手寫偽代碼）＋ B1 閃卡（機器架構、CPU、記憶體）" },
      { id: "d1230d", slot: "keep", sub: "eng", min: 45, pts: 30, title: "英文：卷三聆聽 Part A（第 1 份，戴耳機計時）" },
      { id: "d1230e", slot: "eve", sub: "chi", min: 45, pts: 30, title: "回想：默寫《論語》名句 ＋ 口述《魚我所欲也》主旨（合書）" }
    ]},
    { date: "2026-12-31", stage: 3, exams: [], tasks: [
      { id: "d1231a", slot: "core", sub: "math", min: 90, pts: 45, title: "數學：初中弱項（聯立／百分法／幾何）＋ Ch.1–2 圓的性質、切線重溫" },
      { id: "d1231b", slot: "side", sub: "chi", min: 60, pts: 35, title: "中文：《勸學》＋《師說》（段旨、主旨、名句）" },
      { id: "d1231c", slot: "mid", sub: "chi", min: 90, pts: 45, title: "中文：限時卷一閱讀（第 1 份，含 9 篇）＋ 對卷", detail: "限時做，做完即對；錯嘅抄入錯題本。" },
      { id: "d1231d", slot: "keep", sub: "ict", min: 45, pts: 30, title: "ICT：B2 閃卡（網絡、互聯網）＋ B3 閃卡（系統軟件、OS）" },
      { id: "d1231e", slot: "eve", sub: "chi", min: 45, pts: 30, title: "回想：《師說》結構口述 ＋ 快掃《論語》《魚我所欲也》" }
    ]},
    { date: "2027-01-01", stage: 3, exams: [], tasks: [
      { id: "d0101a", slot: "core", sub: "math", min: 90, pts: 45, title: "數學：限時卷一（1.5 小時）— 計時器一響即停筆", detail: "未做完都照對卷。" },
      { id: "d0101b", slot: "side", sub: "math", min: 60, pts: 35, title: "數學：對卷 ＋ 錯題簿（錯嘅抄低：不等號／實虛線／漏寫理由）" },
      { id: "d0101c", slot: "mid", sub: "chi", min: 90, pts: 45, title: "中文：《岳陽樓記》精讀（景物描寫、抒情、寫作手法）" },
      { id: "d0101d", slot: "keep", sub: "math", min: 45, pts: 30, title: "數學：卷二 MC 技巧 20 題（限時）" },
      { id: "d0101e", slot: "eve", sub: "chi", min: 45, pts: 30, title: "回想：合書講《岳陽樓記》主旨同兩句名句" }
    ]},
    { date: "2027-01-02", stage: 3, exams: [], tasks: [
      { id: "d0102a", slot: "core", sub: "math", min: 90, pts: 45, title: "數學：限時卷二 MC（75 分）＋ 即場對卷" },
      { id: "d0102b", slot: "side", sub: "chi", min: 60, pts: 35, title: "中文：丙組三詩《山居秋暝》《月下獨酌》《登樓》（意象、情感、手法）" },
      { id: "d0102c", slot: "mid", sub: "chi", min: 90, pts: 45, title: "中文：《廉頗藺相如列傳》上（情節、人物關係圖）" },
      { id: "d0102d", slot: "keep", sub: "eng", min: 45, pts: 30, title: "英文：卷三綜合 Part B 資料檔" },
      { id: "d0102e", slot: "eve", sub: "chi", min: 45, pts: 30, title: "回想：三首詩默寫名句 ＋ 講出三首情感分別" }
    ]},
    { date: "2027-01-03", stage: 3, exams: [], tasks: [
      { id: "d0103a", slot: "core", sub: "math", min: 90, pts: 45, title: "數學：專項特訓最弱 2 個課題（揀錯題簿最多嗰兩類）" },
      { id: "d0103b", slot: "side", sub: "chi", min: 60, pts: 35, title: "中文：《廉頗藺相如列傳》下（寫作手法、人物分析）＋ 單元六論證手法" },
      { id: "d0103c", slot: "mid", sub: "chi", min: 90, pts: 45, title: "中文：限時卷二 —— 1 篇甲部實用文（45 分）＋ 乙部命題作文大綱" },
      { id: "d0103d", slot: "keep", sub: "ict", min: 45, pts: 30, title: "ICT：D3–D4（迴圈、陣列、off-by-one）＋ 手寫追蹤表" },
      { id: "d0103e", slot: "eve", sub: "chi", min: 45, pts: 30, title: "回想：9 篇總快測 —— 標記遺忘語譯／名句，抄入錯題本", detail: "呢個係 1/11 中文卷一嘅底。" }
    ]},
    { date: "2027-01-04", stage: 4, exams: [], tasks: [
      { id: "d0104a", slot: "side", sub: "math", min: 60, pts: 35, title: "數學：4A Ch.5 續多項式 ＋ 4B Ch.9 變分 重點題", detail: "放學返嚟趁未累，先做最硬。" },
      { id: "d0104b", slot: "mid", sub: "chi", min: 60, pts: 35, title: "中文：單元六論證手法 ＋ 單元七 重點 ＋ 重做較弱題" },
      { id: "d0104c", slot: "eve", sub: "chi", min: 45, pts: 30, title: "9 篇回想 —— 乙組三篇（師說／岳陽樓記／廉頗藺相如列傳）" }
    ]},
    { date: "2027-01-05", stage: 4, exams: [], tasks: [
      { id: "d0105a", slot: "side", sub: "math", min: 60, pts: 35, title: "數學：5A Ch.3–4 不等式／線性規劃 重點題", detail: "如老師講明唔考線性規劃 → 改做錯題簿最弱 2 課題。" },
      { id: "d0105b", slot: "mid", sub: "chi", min: 60, pts: 35, title: "中文：限時卷一閱讀（第 2 份）＋ 對卷" },
      { id: "d0105c", slot: "eve", sub: "chi", min: 45, pts: 30, title: "9 篇回想 —— 甲組三篇 ＋ 丙組三詩（默名句）" }
    ]},
    { date: "2027-01-06", stage: 4, exams: [], tasks: [
      { id: "d0106a", slot: "side", sub: "math", min: 60, pts: 35, title: "數學：錯題簿 ＋ 公式定理總掃描（唔開新卷）" },
      { id: "d0106b", slot: "mid", sub: "eng", min: 60, pts: 35, title: "英文：限時卷二寫作（Part A 200 字 ＋ Part B speech 大綱）" },
      { id: "d0106c", slot: "eve", sub: "chi", min: 45, pts: 30, title: "9 篇回想 —— 今日只讀最唔熟 3 篇" },
      { id: "d0106d", slot: "prep", sub: "prep", min: 15, pts: 15, title: "準備：執齊計數機、間尺、圓規、量角器、准考證" }
    ]},
    { date: "2027-01-07", stage: 4, exams: [], tasks: [
      { id: "d0107a", slot: "side", sub: "math", min: 45, pts: 30, title: "數學（輕量）：錯題簿 ＋ 公式表，唔做新卷" },
      { id: "d0107b", slot: "mid", sub: "eng", min: 45, pts: 30, title: "英文（輕量）：卷三 20 分鐘聆聽熱身 ＋ 口試 1 分鐘回應" },
      { id: "d0107c", slot: "eve", sub: "chi", min: 45, pts: 30, title: "中文（輕量）：9 篇語譯及核心論點快覽" },
      { id: "d0107d", slot: "prep", sub: "prep", min: 15, pts: 15, title: "準備：執書包（准考證、文具、水）＋ 22:30 上床", detail: "聽日 8:30 數學卷一；唔好開新課題，早啲瞓。" }
    ]},
    { date: "2027-01-08", stage: 5, exams: ["2027-01-08"], tasks: [
      { id: "d0108a", slot: "after", sub: "chi", min: 60, pts: 35, title: "中文：甲組及乙組篇章深度回想（名句、語譯、主旨）", detail: "考完數學休息 2 小時後再做。" }
    ]},
    { date: "2027-01-09", stage: 5, exams: [], tasks: [
      { id: "d0109a", slot: "after", sub: "chi", min: 60, pts: 35, title: "中文：丙組三詩 ＋ 單元六／七 重點" },
      { id: "d0109b", slot: "after", sub: "chi", min: 60, pts: 35, title: "中文：限時 1 篇甲部實用文 ＋ 溫乙部大綱" }
    ]},
    { date: "2027-01-10", stage: 5, exams: [], tasks: [
      { id: "d0110a", slot: "after", sub: "chi", min: 45, pts: 30, title: "中文（輕）：9 篇及實用文格式快覽" },
      { id: "d0110b", slot: "after", sub: "eng", min: 30, pts: 20, title: "英文卷三：30 分鐘核對資料檔格式" },
      { id: "d0110c", slot: "prep", sub: "prep", min: 15, pts: 15, title: "早睡（翌日 8:30 中文卷一）" }
    ]},
    { date: "2027-01-11", stage: 5, exams: ["2027-01-11"], tasks: [
      { id: "d0111a", slot: "after", sub: "eng", min: 60, pts: 35, title: "英文卷三：1 份限時聆聽／綜合熱身", detail: "考完中文，休息過後再做。" }
    ]},
    { date: "2027-01-12", stage: 5, exams: ["2027-01-12"], tasks: [
      { id: "d0112a", slot: "after", sub: "ict", min: 90, pts: 45, title: "ICT X1：B1–B3 高頻筆記 ＋ D1–D6 流程圖／偽代碼／追蹤表", detail: "考完英文卷三，休息過後再做。" }
    ]},
    { date: "2027-01-13", stage: 5, exams: [], tasks: [
      { id: "d0113a", slot: "after", sub: "ict", min: 90, pts: 45, title: "AM：ICT X1 D5–D6 追蹤表／除錯模擬 ＋ B1–B3 選擇題核對", detail: "全日空檔，上午做 ICT。" },
      { id: "d0113b", slot: "after", sub: "eng", min: 90, pts: 45, title: "PM：英文卷二 1 篇 Part A（200w）＋ 1 篇 Part B speech 大綱（400w）", detail: "下午轉英文卷二。" }
    ]},
    { date: "2027-01-14", stage: 5, exams: ["2027-01-14"], tasks: [
      { id: "d0114a", slot: "after", sub: "bafs", min: 60, pts: 35, title: "BAFS（重啟）：折舊（直線法／餘額遞減法）＋ 存貨 NRV 輕鬆重溫", detail: "連續考英文卷二＋ICT 之後，輕鬆熱身，唔好谷。" }
    ]},
    { date: "2027-01-15", stage: 5, exams: [], tasks: [
      { id: "d0115a", slot: "after", sub: "bafs", min: 90, pts: 45, title: "AM：BAFS 合夥 ＋ 分配帳 ＋ 往來帳（重溫）", detail: "全日空檔，上午做 BAFS。" },
      { id: "d0115b", slot: "after", sub: "bafs", min: 60, pts: 35, title: "BAFS：心算自測（折舊／NRV／加成 vs 毛利率）＋ 損益表調整" },
      { id: "d0115c", slot: "after", sub: "eng", min: 45, pts: 30, title: "英文口試：口試 10 分鐘準備紙 2 題 ＋ 1 分鐘回應" }
    ]},
    { date: "2027-01-16", stage: 5, exams: [], tasks: [
      { id: "d0116a", slot: "after", sub: "bafs", min: 120, pts: 60, title: "BAFS：完整操練 合夥＋往來帳＋損益表＋財務狀況表" },
      { id: "d0116b", slot: "after", sub: "eng", min: 60, pts: 35, title: "英文卷一：限時閱讀 Part A＋B（第 1 份）＋ 對卷" }
    ]},
    { date: "2027-01-17", stage: 5, exams: [], tasks: [
      { id: "d0117a", slot: "after", sub: "bafs", min: 90, pts: 45, title: "BAFS：限時綜合題（折舊＋存貨＋加成＋合夥）＋ 錯題簿" },
      { id: "d0117b", slot: "after", sub: "eng", min: 30, pts: 20, title: "英文口試：30 分鐘開聲熱身及過渡語句", detail: "明日 11:30 英文卷四口試。" }
    ]},
    { date: "2027-01-18", stage: 5, exams: ["2027-01-18"], tasks: [
      { id: "d0118a", slot: "after", sub: "eng", min: 90, pts: 45, title: "英文卷一：限時 Part A＋B 閱讀篇章 ＋ 檢討詞彙陷阱", detail: "公社及口試之後，休息過後再做。" }
    ]},
    { date: "2027-01-19", stage: 5, exams: ["2027-01-19"], tasks: [
      { id: "d0119a", slot: "after", sub: "bafs", min: 120, pts: 60, title: "BAFS 全面衝刺：7 個範疇總重溫 ＋ 錯題簿 ＋ 公式表", detail: "考完英文卷一後做。" },
      { id: "d0119b", slot: "prep", sub: "prep", min: 15, pts: 15, title: "早睡（明日 8:30 BAFS）" }
    ]},
    { date: "2027-01-20", stage: 5, exams: ["2027-01-20"], tasks: [
      { id: "d0120a", slot: "prep", sub: "other", min: 0, pts: 10, title: "考完 BAFS：好好放鬆，恭喜完成整個考試！" }
    ]},
  ]
};
