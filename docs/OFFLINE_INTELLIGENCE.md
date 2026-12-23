# Offline Wardrobe Intelligence

## Design

Wardrobe uses a local recommendation pipeline. It does not call a cloud API and does not need network permission.

1. Item metadata is stored in Room.
2. The image analyser samples a downscaled bitmap and estimates a dominant colour when the user leaves the colour field empty.
3. The outfit generator creates candidates from items classified by category/name as tops, bottoms, footwear, layers and accessories.
4. A feature scorer evaluates colour harmony, style compatibility, occasion fit, outfit completeness, wear recency and favourites.
5. A personalized logistic ranker learns from Like / Not for me feedback.

## Quantization

The personal ranker has eight coefficients. It trains with a small logistic-gradient update and quantizes coefficients to signed INT8 after each feedback event. The persisted weight payload is eight bytes before Base64 storage overhead. Inference dequantizes those eight coefficients and performs a small dot product plus sigmoid.

This is not a quantized image-classification neural network. The first release intentionally avoids bundling a large pretrained vision model. Image colour analysis uses Android bitmap sampling, while garment type is confirmed through the item's category. A future garment classifier must be evaluated on-device and shipped only after its INT8 model size, accuracy, latency and RAM use are measured.

## Storage and privacy

- No model download.
- No TensorFlow runtime.
- No internet permission.
- No remote inference.
- Item images stay in private app storage.
- Feedback weights stay in app-private preferences.
- The ranker is approximately eight bytes of coefficient data; app and photograph storage are separate.

## Current limitations

- Garment role classification depends on the category, name and tags entered by the user.
- Occasion matching uses transparent rules and metadata. It does not claim to understand event photographs.
- The compatibility score is a heuristic plus a personalized ranker, not a professionally trained fashion dataset model.
- Weather-aware recommendations are not included in the offline core because live weather data requires a data source.
