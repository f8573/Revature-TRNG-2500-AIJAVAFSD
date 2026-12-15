# Supervised and Unsupervised Learning Answers

| # | Learning | Type | Reason |
|---:|---|---|---|
| 1 | Supervised | Regression | The labeled sale prices are continuous values to predict. |
| 2 | Supervised | Binary classification | Each email has one of two known labels: spam or not spam. |
| 3 | Unsupervised | Clustering | The task groups shoppers by similarity without predefined labels. |
| 4 | Supervised | Regression | Historical temperatures provide numeric targets for forecasting. |
| 5 | Supervised | Multiclass classification | Each image is labeled as one of ten digit classes. |
| 6 | Unsupervised | Association rule mining | Transaction baskets reveal items that frequently occur together. |
| 7 | Supervised | Binary classification | Confirmed fraud examples provide labels for fraud versus legitimate. |
| 8 | Unsupervised | Anomaly detection | The system must identify unusual traffic without labeled attacks. |
| 9 | Unsupervised | Dimensionality reduction | The task maps many features to two summary dimensions without targets. |
| 10 | Supervised | Regression | Exam scores are numeric targets paired with study-hour examples. |
| 11 | Supervised | Binary classification | Biopsy examples are labeled benign or malignant. |
| 12 | Unsupervised | Clustering | The archive has no tags, so the model groups similar articles into topics. |
| 13 | Supervised | Binary classification | Historical cancellations provide yes-or-no training labels. |
| 14 | Supervised | Regression | The number of rentals is a numeric value to estimate. |
| 15 | Unsupervised | Clustering | Pixels are grouped by similarity without ground-truth land labels. |
| 16 | Supervised | Regression | Fuel economy is a numeric target learned from engine specifications. |
| 17 | Supervised | Multiclass classification | Tagged reviews provide positive, negative, or neutral labels. |
| 18 | Unsupervised | Dimensionality reduction | The image is represented with fewer components while retaining important information. |
| 19 | Unsupervised | Association rule mining | Purchase records reveal products commonly bought together. |
| 20 | Supervised | Binary classification | Past applicants have known default or non-default outcomes. |
| 21 | Unsupervised | Anomaly detection | Normal-only readings provide a baseline for spotting unusual parts. |
| 22 | Supervised | Regression | Closing price is a continuous numeric target from historical examples. |
| 23 | Supervised | Multiclass classification | The measured flowers have known species labels. |
| 24 | Unsupervised | Clustering | Songs are grouped by audio similarity without genre labels. |
| 25 | Supervised | Regression | Delivery time in minutes is a numeric target. |
| 26 | Supervised | Multiclass classification | Labeled documents identify one language class among several. |
| 27 | Unsupervised | Clustering | Unlabeled tickets are grouped by recurring themes. |
| 28 | Supervised | Regression | Age is a numeric target estimated from labeled photos. |
| 29 | Supervised | Binary classification | Lab examples are labeled as diabetes or no diabetes. |
| 30 | Unsupervised | Dimensionality reduction | High-dimensional word vectors are projected onto two dimensions. |
| 31 | Supervised | Regression | Salary is numeric and is paired with years of experience. |
| 32 | Unsupervised | Anomaly detection | The system must find abnormal logs without labeled failures. |
| 33 | Supervised | Multiclass classification | Labeled employee images identify which person is at the door. |
| 34 | Unsupervised | Clustering | Similar documents are grouped without predefined duplicate labels. |
| 35 | Supervised | Regression | Building energy use is a numeric future value. |
| 36 | Unsupervised | Association rule mining | Sessions reveal web pages that commonly occur together. |
| 37 | Supervised | Multiclass classification | Tagged images provide cat, dog, or bird labels. |
| 38 | Supervised | Binary classification | The prediction is the discrete outcome rain or no rain, even if expressed as a probability. |
| 39 | Unsupervised | Anomaly detection | The model flags spending that differs from the account's normal pattern. |
| 40 | Supervised | Regression | Units sold are a numeric target to forecast. |
| 41 | Supervised | Multiclass classification | The patient is assigned one of five disease categories. |
| 42 | Unsupervised | Clustering | Communities are groups discovered from network connections without labels. |
| 43 | Supervised | Regression | Crop yield in tons is a continuous numeric target. |
| 44 | Supervised | Binary classification | Labeled tweets are assigned hate-speech or not-hate-speech classes. |
| 45 | Unsupervised | Dimensionality reduction | The survey's many questions are summarized by a smaller set of factors. |
| 46 | Supervised | Regression | Insurance cost is a numeric amount to estimate. |
| 47 | Unsupervised | Clustering | Genes with similar expression patterns are grouped without target labels. |
| 48 | Supervised | Multiclass classification | Each transaction is assigned one of twelve known expense categories. |
| 49 | Unsupervised | Dimensionality reduction | Many sensor channels are compressed into fewer summary signals. |
| 50 | Supervised | Regression | I would model the ordered star rating as a numeric target, while classification is also possible if ratings are treated as separate classes. |

## Reflection Answers

1. Cases 7 and 8 both say “detect,” but confirmed fraud labels make case 7 supervised classification, while the absence of attack labels makes case 8 unsupervised anomaly detection.
2. A probability can be thresholded into the two class labels rain and no rain, so the task remains classification.
3. A 1-to-5 rating can be treated as a numeric score for regression or as one of five classes for classification; I would choose regression when the goal is to predict the ordered rating and minimize rating-distance error.
4. Examples: **classification**—label a labeled transaction as legitimate or fraud; **regression**—predict a home's monthly energy bill; **clustering**—group unlabeled support requests by topic; **dimensionality reduction**—compress 100 sensor readings into five components; **association rules**—find grocery items often purchased together; **anomaly detection**—flag an unusual temperature from a baseline of normal readings.
