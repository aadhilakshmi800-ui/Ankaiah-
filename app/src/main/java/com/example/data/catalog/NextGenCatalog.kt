package com.example.data.catalog

import com.example.data.local.ExperimentEntity
import com.example.model.AiModelSpec
import com.example.model.BiText
import com.example.model.CourseItem
import com.example.model.CourseLevel
import com.example.model.DevGuideItem
import com.example.model.LessonItem
import com.example.model.QuizQuestion

object NextGenCatalog {

    val courses: List<CourseItem> = listOf(
        CourseItem(
            id = "ai_ml_foundations",
            title = BiText("AI & Machine Learning Foundations", "AI & మెషిన్ లెర్నింగ్ పునాదులు"),
            category = BiText("AI & ML", "AI & ML"),
            level = CourseLevel.BEGINNER,
            description = BiText(
                "Understand supervised, unsupervised, and reinforcement learning with real-world examples.",
                "సూపర్‌వైజ్డ్, అన్‌సూపర్‌వైజ్డ్ మరియు రీయిన్‌ఫోర్స్‌మెంట్ లెర్నింగ్‌లను సులభమైన ఉదాహరణలతో నేర్చుకోండి."
            ),
            lessons = listOf(
                LessonItem(
                    id = "aiml_1",
                    title = BiText("What is Artificial Intelligence?", "కృత్రిమ మేధస్సు (AI) అంటే ఏమిటి?"),
                    durationMinutes = 10,
                    summary = BiText(
                        "AI enables software to perceive context, reason over patterns, and make predictions. Narrow AI powers voice assistants, medical imaging, and smart recommendations.",
                        "AI సాఫ్ట్‌వేర్ డేటాలోని నమూనాలను గుర్తించి, అర్థం చేసుకొని, తెలివైన నిర్ణయాలు తీసుకోవడానికి సహాయపడుతుంది. వాయిస్ అసిస్టెంట్లు, మెడికల్ స్కాన్లు మరియు సిఫార్సులలో ఇది ఉపయోగపడుతుంది."
                    )
                ),
                LessonItem(
                    id = "aiml_2",
                    title = BiText("Supervised vs Unsupervised Learning", "సూపర్‌వైజ్డ్ vs అన్‌సూపర్‌వైజ్డ్ లెర్నింగ్"),
                    durationMinutes = 14,
                    summary = BiText(
                        "Supervised learning trains on labeled input-output pairs (like spam detection), while unsupervised learning discovers hidden clusters in unlabeled data.",
                        "సూపర్‌వైజ్డ్ లెర్నింగ్ లేబుల్ చేసిన డేటాతో (ఉదా: స్పామ్ గుర్తింపు) శిక్షణ పొందుతుంది. అన్‌సూపర్‌వైజ్డ్ లెర్నింగ్ లేబుల్ లేని డేటాలో దాగి ఉన్న సమూహాలను కనుగొంటుంది."
                    ),
                    codeSnippet = """
                        from sklearn.linear_model import LogisticRegression
                        model = LogisticRegression()
                        model.fit(X_train, y_train)
                        print("Accuracy:", model.score(X_test, y_test))
                    """.trimIndent()
                ),
                LessonItem(
                    id = "aiml_3",
                    title = BiText("Evaluating Models: Precision & Recall", "మోడల్ మూల్యాంకనం: ప్రెసిషన్ & రీకాల్"),
                    durationMinutes = 12,
                    summary = BiText(
                        "Accuracy alone can mislead on imbalanced datasets. Precision measures true positives among predicted positives; Recall measures coverage of actual positives.",
                        "అసమతుల్య డేటాలో కేవలం Accuracy సరిపోదు. Precision ఖచ్చితత్వాన్ని, Recall వాస్తవ పాజిటివ్ కవరేజీని కొలుస్తాయి."
                    )
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_aiml_1",
                    prompt = BiText(
                        "Which learning paradigm uses labeled training examples?",
                        "లేబుల్ చేసిన శిక్షణ డేటాను ఏ లెర్నింగ్ విధానం ఉపయోగిస్తుంది?"
                    ),
                    options = listOf(
                        BiText("Supervised Learning", "సూపర్‌వైజ్డ్ లెర్నింగ్"),
                        BiText("Unsupervised Clustering", "అన్‌సూపర్‌వైజ్డ్ క్లస్టరింగ్"),
                        BiText("Random Search", "ర్యాండమ్ సెర్చ్")
                    ),
                    correctIndex = 0
                ),
                QuizQuestion(
                    id = "q_aiml_2",
                    prompt = BiText(
                        "Which metric best captures false alarms in a spam filter?",
                        "స్పామ్ ఫిల్టర్‌లో తప్పుడు హెచ్చరికలను ఏ మెట్రిక్ బాగా చూపిస్తుంది?"
                    ),
                    options = listOf(
                        BiText("Precision", "ప్రెసిషన్"),
                        BiText("Parameter Count", "పారామీటర్ల సంఖ్య"),
                        BiText("Disk Size", "డిస్క్ పరిమాణం")
                    ),
                    correctIndex = 0
                )
            )
        ),
        CourseItem(
            id = "python_for_ai",
            title = BiText("Python Programming for AI", "AI కోసం పైథాన్ ప్రోగ్రామింగ్"),
            category = BiText("Python", "పైథాన్"),
            level = CourseLevel.BEGINNER,
            description = BiText(
                "Master NumPy vectors, Pandas dataframes, and clean Pythonic pipelines for machine learning.",
                "మెషిన్ లెర్నింగ్ కోసం NumPy వెక్టర్లు, Pandas డేటాఫ్రేమ్‌లు మరియు పైథాన్ పైప్‌లైన్లను నేర్చుకోండి."
            ),
            lessons = listOf(
                LessonItem(
                    id = "py_1",
                    title = BiText("Vectorized Math with NumPy", "NumPy తో వెక్టర్ గణితం"),
                    durationMinutes = 12,
                    summary = BiText(
                        "NumPy replaces slow Python loops with C-backed vectorized array operations essential for neural network tensor math.",
                        "NumPy నెమ్మదైన పైథాన్ లూప్‌ల స్థానంలో వేగవంతమైన వెక్టర్ ఆపరేషన్లను అందిస్తుంది. న్యూరల్ నెట్‌వర్క్ గణనలకు ఇది కీలకం."
                    ),
                    codeSnippet = """
                        import numpy as np
                        weights = np.array([0.4, -0.2, 0.8])
                        inputs = np.array([1.0, 2.0, 0.5])
                        activation = np.dot(weights, inputs)
                        print(f"Dot product: {activation:.2f}")
                    """.trimIndent()
                ),
                LessonItem(
                    id = "py_2",
                    title = BiText("Data Cleaning with Pandas", "Pandas తో డేటా శుభ్రపరచడం"),
                    durationMinutes = 15,
                    summary = BiText(
                        "Clean missing values, normalize columns, and split datasets cleanly before feeding features into ML models.",
                        "ML మోడళ్లకు డేటాను పంపే ముందు ఖాళీ విలువలను సరిచేసి, ఫీచర్లను నార్మలైజ్ చేయడం ఎలాగో తెలుసుకోండి."
                    ),
                    codeSnippet = """
                        import pandas as pd
                        df = pd.read_csv("students.csv").dropna()
                        df["score_norm"] = df["score"] / 100.0
                    """.trimIndent()
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_py_1",
                    prompt = BiText(
                        "Why do AI engineers prefer NumPy arrays over standard Python lists?",
                        "AI ఇంజనీర్లు సాధారణ పైథాన్ లిస్ట్‌ల కంటే NumPy అరేలను ఎందుకు ఇష్టపడతారు?"
                    ),
                    options = listOf(
                        BiText("Fast vectorized C-backed math", "వేగవంతమైన వెక్టర్ గణనలు"),
                        BiText("Larger file sizes", "పెద్ద ఫైల్ సైజులు"),
                        BiText("No numeric support", "సంఖ్యలకు మద్దతు లేకపోవడం")
                    ),
                    correctIndex = 0
                ),
                QuizQuestion(
                    id = "q_py_2",
                    prompt = BiText(
                        "Which library is standard for tabular data cleaning in Python?",
                        "పైథాన్‌లో టేబుల్ డేటాను శుభ్రపరచడానికి ఏ లైబ్రరీని ఉపయోగిస్తారు?"
                    ),
                    options = listOf(
                        BiText("Pandas", "పాండాస్ (Pandas)"),
                        BiText("Turtle", "టర్టిల్"),
                        BiText("Tkinter", "టికింటర్")
                    ),
                    correctIndex = 0
                )
            )
        ),
        CourseItem(
            id = "deep_learning_basics",
            title = BiText("Deep Learning & Neural Networks", "డీప్ లెర్నింగ్ & న్యూరల్ నెట్‌వర్క్స్"),
            category = BiText("Deep Learning", "డీప్ లెర్నింగ్"),
            level = CourseLevel.INTERMEDIATE,
            description = BiText(
                "Explore perceptrons, activation functions, backpropagation, and Transformer attention.",
                "పెర్సెప్ట్రాన్‌లు, యాక్టివేషన్ ఫంక్షన్లు, బ్యాక్‌ప్రొపగేషన్ మరియు ట్రాన్స్‌ఫార్మర్ అటెన్షన్‌లను నేర్చుకోండి."
            ),
            lessons = listOf(
                LessonItem(
                    id = "dl_1",
                    title = BiText("Inside a Neural Layer & ReLU", "న్యూరల్ లేయర్ & ReLU పనితీరు"),
                    durationMinutes = 16,
                    summary = BiText(
                        "Each neuron computes a weighted sum plus bias, followed by a non-linear activation like ReLU(x) = max(0, x) so deep networks can learn complex curves.",
                        "ప్రతి న్యూరాన్ బరువుల మొత్తాన్ని గణించి ReLU వంటి నాన్-లీనియర్ ఫంక్షన్‌ను వర్తింపజేస్తుంది. దీనివల్ల క్లిష్టమైన నమూనాలను నేర్చుకోగలదు."
                    ),
                    codeSnippet = """
                        import torch
                        import torch.nn as nn
                        layer = nn.Sequential(nn.Linear(128, 64), nn.ReLU(), nn.Linear(64, 10))
                    """.trimIndent()
                ),
                LessonItem(
                    id = "dl_2",
                    title = BiText("Backpropagation & Gradient Descent", "బ్యాక్‌ప్రొపగేషన్ & గ్రేడియంట్ డిసెంట్"),
                    durationMinutes = 18,
                    summary = BiText(
                        "Loss gradients flow backward via the chain rule so optimizers like AdamW nudge weights toward lower prediction error.",
                        "లాస్ గ్రేడియంట్లు వెనుకకు ప్రవహించి AdamW వంటి ఆప్టిమైజర్ల ద్వారా లోపాన్ని తగ్గిస్తాయి."
                    )
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_dl_1",
                    prompt = BiText(
                        "What does ReLU(x) return when x is negative?",
                        "x రుణాత్మకంగా ఉన్నప్పుడు ReLU(x) ఏ విలువను ఇస్తుంది?"
                    ),
                    options = listOf(
                        BiText("0", "0"),
                        BiText("x squared", "x వర్గం"),
                        BiText("Infinity", "అనంతం")
                    ),
                    correctIndex = 0
                ),
                QuizQuestion(
                    id = "q_dl_2",
                    prompt = BiText(
                        "Which mechanism allows LLMs to weigh relationships across all tokens?",
                        "LLMలు వాక్యంలోని అన్ని పదాల మధ్య సంబంధాన్ని ఎలా అర్థం చేసుకుంటాయి?"
                    ),
                    options = listOf(
                        BiText("Self-Attention", "సెల్ఫ్-అటెన్షన్"),
                        BiText("Bubble Sort", "బబుల్ సార్ట్"),
                        BiText("CSV Parsing", "CSV పార్సింగ్")
                    ),
                    correctIndex = 0
                )
            )
        ),
        CourseItem(
            id = "generative_ai_agents",
            title = BiText("Generative AI & Agentic Systems", "జెనరేటివ్ AI & ఏజెంటిక్ సిస్టమ్స్"),
            category = BiText("GenAI", "జెనరేటివ్ AI"),
            level = CourseLevel.ADVANCED,
            description = BiText(
                "Architect RAG pipelines, structured JSON schemas, and multi-step tool-calling AI agents.",
                "RAG పైప్‌లైన్లు, JSON స్కీమాలు మరియు టూల్-కాలింగ్ AI ఏజెంట్లను నిర్మించడం నేర్చుకోండి."
            ),
            lessons = listOf(
                LessonItem(
                    id = "gen_1",
                    title = BiText("Retrieval-Augmented Generation (RAG)", "RAG ఆర్కిటెక్చర్"),
                    durationMinutes = 20,
                    summary = BiText(
                        "RAG embeds domain documents into vector indexes and injects verified context chunks into the model prompt to eliminate hallucinations.",
                        "RAG డాక్యుమెంట్లను వెక్టర్లుగా మార్చి, సరైన సమాచారాన్ని ప్రాంప్ట్‌లో జోడించి ఖచ్చితమైన సమాధానాలను పొందుతుంది."
                    )
                ),
                LessonItem(
                    id = "gen_2",
                    title = BiText("Structured Outputs & Tool Use", "స్ట్రక్చర్డ్ అవుట్‌పుట్ & టూల్ యూజ్"),
                    durationMinutes = 18,
                    summary = BiText(
                        "Enforce deterministic JSON schemas and bind safe backend functions so agents can query databases and trigger workflows reliably.",
                        "JSON స్కీమాలు మరియు సురక్షిత ఫంక్షన్లను ఉపయోగించి AI ఏజెంట్లతో విశ్వసనీయమైన వర్క్‌ఫ్లోలను రూపొందించండి."
                    )
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_gen_1",
                    prompt = BiText(
                        "How does RAG improve factual accuracy?",
                        "RAG వాస్తవిక ఖచ్చితత్వాన్ని ఎలా మెరుగుపరుస్తుంది?"
                    ),
                    options = listOf(
                        BiText("Grounds prompts in retrieved documents", "డాక్యుమెంట్ల నుండి తాజా సమాచారాన్ని జోడిస్తుంది"),
                        BiText("Disables attention layers", "అటెన్షన్ లేయర్లను ఆపివేస్తుంది"),
                        BiText("Removes system instructions", "సిస్టమ్ సూచనలను తొలగిస్తుంది")
                    ),
                    correctIndex = 0
                )
            )
        )
    )

    val devGuides: List<DevGuideItem> = listOf(
        DevGuideItem(
            id = "dev_api_proxy",
            title = BiText("Zero-Trust AI API Architecture", "సురక్షిత AI API ఆర్కిటెక్చర్"),
            tag = "SECURITY · BACKEND",
            summary = BiText(
                "Never embed raw API secrets in client bundles. Route AI inference via Firebase AI Logic + App Check or a verified server proxy.",
                "క్లయింట్ కోడ్‌లో API కీలను ఎప్పుడూ ఉంచవద్దు. Firebase AI Logic + App Check లేదా సురక్షిత బ్యాకెండ్ ప్రాక్సీని ఉపయోగించండి."
            ),
            codeExample = """
                // Secure Android pattern via Firebase AI Logic
                val model = Firebase.ai.generativeModel(
                    modelName = "gemini-4-hydrogen",
                    generationConfig = generationConfig {
                        thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
                    }
                )
            """.trimIndent()
        ),
        DevGuideItem(
            id = "dev_streaming_ui",
            title = BiText("Streaming Token UI Pipeline", "స్ట్రీమింగ్ టోకెన్ UI పైప్‌లైన్"),
            tag = "KOTLIN · COROUTINES",
            summary = BiText(
                "Stream incremental model chunks into a StateFlow buffer so users see answers in milliseconds instead of waiting for full completion.",
                "పూర్తి సమాధానం కోసం వేచి ఉండకుండా StateFlow ద్వారా స్ట్రీమింగ్ చంక్‌లను తక్షణమే UI లో చూపించండి."
            ),
            codeExample = """
                model.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { delta ->
                        buffer.append(delta)
                        _uiState.value = UiState.Streaming(buffer.toString())
                    }
                }
            """.trimIndent()
        ),
        DevGuideItem(
            id = "dev_rag_blueprint",
            title = BiText("Bilingual Telugu-English RAG Blueprint", "ద్విభాషా తెలుగు-ఇంగ్లీష్ RAG బ్లూప్రింట్"),
            tag = "NLP · TELUGU AI",
            summary = BiText(
                "Use multilingual embeddings, UTF-8 normalization, and language-aware system prompts to build inclusive regional AI tutors.",
                "బహుభాషా ఎంబెడింగ్‌లు మరియు భాషా ప్రాంప్ట్‌లను ఉపయోగించి తెలుగు & ఇంగ్లీష్ AI ట్యూటర్లను నిర్మించండి."
            ),
            codeExample = """
                systemInstruction = content {
                    text("Respond clearly in Telugu or English matching user preference.")
                }
            """.trimIndent()
        )
    )

    val aiModels: List<AiModelSpec> = listOf(
        AiModelSpec(
            name = "gemini-4-hydrogen",
            family = "Flagship Multimodal",
            latencyTier = BiText("Ultra-Balanced", "సమతుల్య వేగం"),
            bestFor = BiText("Bilingual reasoning, coding & multimodal apps", "ద్విభాషా తర్కం, కోడింగ్ & మల్టీమోడల్ యాప్స్"),
            contextWindow = "1M tokens"
        ),
        AiModelSpec(
            name = "gemini-3.5-flash-lite",
            family = "High-Throughput Lite",
            latencyTier = BiText("Sub-Second", "అత్యంత వేగవంతం"),
            bestFor = BiText("Real-time study cards, routing & live chat", "రియల్-టైమ్ స్టడీ కార్డ్స్ & లైవ్ చాట్"),
            contextWindow = "1M tokens"
        ),
        AiModelSpec(
            name = "gemini-nano-banana-2.1",
            family = "Visual Synthesis",
            latencyTier = BiText("Creative Studio", "క్రియేటివ్ స్టూడియో"),
            bestFor = BiText("High-contrast 3D concepts & image editing", "3D కాన్సెప్ట్స్ & ఇమేజ్ ఎడిటింగ్"),
            contextWindow = "Multimodal"
        )
    )

    fun seedExperiments(): List<ExperimentEntity> = listOf(
        ExperimentEntity(
            id = "exp_telugu_tutor",
            titleEn = "Bilingual Telugu STEM Tutor",
            titleTe = "తెలుగు-ఇంగ్లీష్ STEM AI ట్యూటర్",
            summaryEn = "Voice-first AI tutor explaining Physics and Python concepts in natural conversational Telugu and English.",
            summaryTe = "భౌతిక శాస్త్రం మరియు పైథాన్ పాఠాలను సులభమైన తెలుగు మరియు ఇంగ్లీష్‌లో వివరించే AI ట్యూటర్.",
            category = "Project Idea",
            difficulty = "Intermediate",
            status = "Prototyping",
            bookmarked = true,
            isUserCreated = false,
            techStack = "Gemini · Speech API · Kotlin"
        ),
        ExperimentEntity(
            id = "exp_crop_vision",
            titleEn = "AgriVision Leaf Diagnostics",
            titleTe = "అగ్రివిజన్ పంట వ్యాధి గుర్తింపు",
            summaryEn = "Multimodal edge+cloud vision experiment detecting crop health anomalies and suggesting organic remedies.",
            summaryTe = "ఆకుల ఫోటోల ద్వారా పంట వ్యాధులను గుర్తించి పరిష్కారాలను సూచించే మల్టీమోడల్ AI ప్రయోగం.",
            category = "Experiment",
            difficulty = "Intermediate",
            status = "Exploring",
            bookmarked = false,
            isUserCreated = false,
            techStack = "Vision AI · CameraX · TFLite"
        ),
        ExperimentEntity(
            id = "exp_speculative_decoding",
            titleEn = "Speculative Decoding Latency Study",
            titleTe = "స్పెక్యులేటివ్ డీకోడింగ్ వేగ పరిశోధన",
            summaryEn = "Research brief on pairing compact draft models with flagship verifiers to cut mobile AI response times by 2.4x.",
            summaryTe = "చిన్న డ్రాఫ్ట్ మోడళ్లను ప్రధాన మోడళ్లతో జతచేసి AI వేగాన్ని 2.4 రెట్లు పెంచే పరిశోధన.",
            category = "Research",
            difficulty = "Advanced",
            status = "Completed",
            bookmarked = false,
            isUserCreated = false,
            techStack = "Transformers · KV Cache"
        ),
        ExperimentEntity(
            id = "exp_open_datasets",
            titleEn = "Indic & Telugu Open AI Datasets",
            titleTe = "తెలుగు & భారతీయ AI డేటాసెట్ వనరులు",
            summaryEn = "Curated starter benchmarks, tokenizer guides, and evaluation suites for Telugu NLP developers.",
            summaryTe = "తెలుగు NLP డెవలపర్ల కోసం ఎంపిక చేసిన డేటాసెట్లు, టోకెనైజర్ గైడ్లు మరియు బెంచ్‌మార్క్ వనరులు.",
            category = "Resource",
            difficulty = "Beginner",
            status = "Exploring",
            bookmarked = false,
            isUserCreated = false,
            techStack = "HuggingFace · Datasets · Python"
        )
    )
}
