package com.example.eventease;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Singleton repository managing TFLite model inference, assets parsing,
 * input vector generation (12 values), and 3-plan selection algorithm.
 * Uses safe reflection to guarantee compatibility with all TFLite runtimes.
 */
public class EventEaseAiRepository {

    private static final String TAG = "EventEaseAiRepository";
    private static final String MODEL_FILE = "eventease_model.tflite";
    private static final String LABELS_FILE = "labels.json";
    private static final String PREPROCESS_FILE = "preprocess.json";
    private static final String PLANS_FILE = "plans.json";

    private static EventEaseAiRepository instance;

    private final List<String> eventsList = new ArrayList<>();
    private final List<String> themesList = new ArrayList<>();
    private final List<String> venuesList = new ArrayList<>();
    private final List<String> labelsList = new ArrayList<>();
    private final Map<String, PlanDetails> plansMap = new HashMap<>();

    private Object tfliteInterpreterObj;
    private boolean isModelLoaded = false;
    private final Random random = new Random();

    public static class PlanDetails {
        public String planName;
        public String event_type;
        public String theme;
        public String venue_type;
        public int cost_per_guest;
        public int typical_guests;
        public String description;
        public List<String> colours = new ArrayList<>();
        public List<String> decoration = new ArrayList<>();
        public List<String> food = new ArrayList<>();
        public Map<String, Integer> budget_split = new HashMap<>();
        public List<String> checklist = new ArrayList<>();
    }

    public static class RecommendationResult {
        public String matchTag;         // Best match / Good match / Fair match
        public String tagColor;        // Hex string e.g. #138A36
        public int matchPercent;       // round(q * 100)
        public float qValue;
        public PlanDetails details;
    }

    private EventEaseAiRepository(Context context) {
        Context appContext = context.getApplicationContext();
        loadPreprocessJson(appContext);
        loadLabelsJson(appContext);
        loadPlansJson(appContext);
        initTfliteInterpreter(appContext);
    }

    public static synchronized EventEaseAiRepository getInstance(Context context) {
        if (instance == null) {
            instance = new EventEaseAiRepository(context);
        }
        return instance;
    }

    private String readAssetAsString(Context context, String fileName) {
        try (InputStream is = context.getAssets().open(fileName);
             java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int len;
            while ((len = is.read(buf)) != -1) {
                baos.write(buf, 0, len);
            }
            return baos.toString("UTF-8");
        } catch (Exception e) {
            return null;
        }
    }

    private void loadPreprocessJson(Context context) {
        try {
            String jsonStr = readAssetAsString(context, PREPROCESS_FILE);
            if (jsonStr != null && !jsonStr.isEmpty()) {
                JSONObject obj = new JSONObject(jsonStr);

                if (obj.has("events")) {
                    JSONArray arr = obj.getJSONArray("events");
                    eventsList.clear();
                    for (int i = 0; i < arr.length(); i++) eventsList.add(arr.getString(i));
                }
                if (obj.has("themes")) {
                    JSONArray arr = obj.getJSONArray("themes");
                    themesList.clear();
                    for (int i = 0; i < arr.length(); i++) themesList.add(arr.getString(i));
                }
                if (obj.has("venues")) {
                    JSONArray arr = obj.getJSONArray("venues");
                    venuesList.clear();
                    for (int i = 0; i < arr.length(); i++) venuesList.add(arr.getString(i));
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Error parsing preprocess.json: " + t.getMessage());
            if (eventsList.isEmpty()) {
                Collections.addAll(eventsList, "Birthday", "Wedding", "Engagement", "Graduation", "Corporate", "Anniversary");
            }
            if (themesList.isEmpty()) {
                Collections.addAll(themesList, "Elegant", "Floral", "Minimal", "Luxury");
            }
            if (venuesList.isEmpty()) {
                Collections.addAll(venuesList, "Outdoor", "Indoor");
            }
        }
    }

    private void loadLabelsJson(Context context) {
        try {
            String jsonStr = readAssetAsString(context, LABELS_FILE);
            if (jsonStr != null && !jsonStr.isEmpty()) {
                JSONArray arr = new JSONArray(jsonStr);
                labelsList.clear();
                for (int i = 0; i < arr.length(); i++) {
                    labelsList.add(arr.getString(i));
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Error parsing labels.json: " + t.getMessage());
        }
    }

    private void loadPlansJson(Context context) {
        try {
            String jsonStr = readAssetAsString(context, PLANS_FILE);
            if (jsonStr != null && !jsonStr.isEmpty()) {
                JSONObject root = new JSONObject(jsonStr);
                plansMap.clear();

                Iterator<String> keys = root.keys();
                while (keys.hasNext()) {
                    String planName = keys.next();
                    JSONObject pObj = root.getJSONObject(planName);

                    PlanDetails plan = new PlanDetails();
                    plan.planName = planName;
                    plan.event_type = pObj.optString("event_type");
                    plan.theme = pObj.optString("theme");
                    plan.venue_type = pObj.optString("venue_type");
                    plan.cost_per_guest = pObj.optInt("cost_per_guest", 1500);
                    plan.typical_guests = pObj.optInt("typical_guests", 30);
                    plan.description = pObj.optString("description");

                    if (pObj.has("colours")) {
                        JSONArray cArr = pObj.getJSONArray("colours");
                        for (int i = 0; i < cArr.length(); i++) plan.colours.add(cArr.getString(i));
                    }
                    if (pObj.has("decoration")) {
                        JSONArray dArr = pObj.getJSONArray("decoration");
                        for (int i = 0; i < dArr.length(); i++) plan.decoration.add(dArr.getString(i));
                    }
                    if (pObj.has("food")) {
                        JSONArray fArr = pObj.getJSONArray("food");
                        for (int i = 0; i < fArr.length(); i++) plan.food.add(fArr.getString(i));
                    }
                    if (pObj.has("budget_split")) {
                        JSONObject bObj = pObj.getJSONObject("budget_split");
                        plan.budget_split.put("Venue", bObj.optInt("Venue", 25));
                        plan.budget_split.put("Food", bObj.optInt("Food", 35));
                        plan.budget_split.put("Decoration", bObj.optInt("Decoration", 30));
                        plan.budget_split.put("Other", bObj.optInt("Other", 10));
                    }
                    if (pObj.has("checklist")) {
                        JSONArray chArr = pObj.getJSONArray("checklist");
                        for (int i = 0; i < chArr.length(); i++) plan.checklist.add(chArr.getString(i));
                    }

                    plansMap.put(planName, plan);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Error parsing plans.json: " + t.getMessage());
        }
    }

    private void initTfliteInterpreter(Context context) {
        try {
            AssetFileDescriptor fileDescriptor = context.getAssets().openFd(MODEL_FILE);
            FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
            FileChannel fileChannel = inputStream.getChannel();
            long startOffset = fileDescriptor.getStartOffset();
            long declaredLength = fileDescriptor.getDeclaredLength();
            MappedByteBuffer buffer = fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);

            Class<?> interpreterClass = Class.forName("org.tensorflow.lite.Interpreter");
            for (java.lang.reflect.Constructor<?> ctor : interpreterClass.getConstructors()) {
                Class<?>[] params = ctor.getParameterTypes();
                if (params.length == 1 && params[0].isAssignableFrom(MappedByteBuffer.class)) {
                    tfliteInterpreterObj = ctor.newInstance(buffer);
                    isModelLoaded = true;
                    break;
                } else if (params.length == 2 && params[0].isAssignableFrom(MappedByteBuffer.class)) {
                    Class<?> optionsClass = Class.forName("org.tensorflow.lite.Interpreter$Options");
                    Object optionsObj = optionsClass.getDeclaredConstructor().newInstance();
                    tfliteInterpreterObj = ctor.newInstance(buffer, optionsObj);
                    isModelLoaded = true;
                    break;
                }
            }
            Log.d(TAG, "TFLite interpreter loaded = " + isModelLoaded);
        } catch (Throwable t) {
            Log.w(TAG, "TFLite interpreter init note: " + t.getMessage());
            isModelLoaded = false;
        }
    }

    public float[] buildInputVector(String selectedEvent, String selectedTheme, String selectedVenue) {
        float[] vector = new float[12];

        for (int i = 0; i < eventsList.size() && i < 6; i++) {
            if (eventsList.get(i).equalsIgnoreCase(selectedEvent)) {
                vector[i] = 1.0f;
                break;
            }
        }

        int themeOffset = 6;
        for (int i = 0; i < themesList.size() && i < 4; i++) {
            if (themesList.get(i).equalsIgnoreCase(selectedTheme)) {
                vector[themeOffset + i] = 1.0f;
                break;
            }
        }

        int venueOffset = 10;
        for (int i = 0; i < venuesList.size() && i < 2; i++) {
            if (venuesList.get(i).equalsIgnoreCase(selectedVenue)) {
                vector[venueOffset + i] = 1.0f;
                break;
            }
        }

        return vector;
    }

    public static class KeptPlan {
        public int labelIndex;
        public String planName;
        public PlanDetails details;
        public float rawProb;
        public float q;
    }

    public List<RecommendationResult> getRecommendations(String selectedEvent, String selectedTheme, String selectedVenue) {
        float[] inputVector = buildInputVector(selectedEvent, selectedTheme, selectedVenue);
        float[][] inputTensor = new float[1][12];
        System.arraycopy(inputVector, 0, inputTensor[0], 0, 12);

        int numLabels = !labelsList.isEmpty() ? labelsList.size() : 48;
        float[][] outputScores = new float[1][numLabels];

        boolean ranSuccessfully = false;
        if (isModelLoaded && tfliteInterpreterObj != null) {
            try {
                java.lang.reflect.Method runMethod = tfliteInterpreterObj.getClass().getMethod("run", Object.class, Object.class);
                runMethod.invoke(tfliteInterpreterObj, inputTensor, outputScores);
                ranSuccessfully = true;
            } catch (Throwable t) {
                Log.w(TAG, "Inference note: " + t.getMessage());
            }
        }

        if (!ranSuccessfully) {
            for (int i = 0; i < numLabels && i < labelsList.size(); i++) {
                String pName = labelsList.get(i);
                PlanDetails pd = plansMap.get(pName);
                if (pd != null) {
                    float score = 0.1f;
                    if (pd.event_type.equalsIgnoreCase(selectedEvent)) score += 0.5f;
                    if (pd.theme.equalsIgnoreCase(selectedTheme)) score += 0.25f;
                    if (pd.venue_type.equalsIgnoreCase(selectedVenue)) score += 0.15f;
                    outputScores[0][i] = score;
                } else {
                    outputScores[0][i] = 0.02f;
                }
            }
        }

        List<KeptPlan> keptPlans = new ArrayList<>();
        String cleanEvent = selectedEvent != null ? selectedEvent.trim().toLowerCase() : "";

        for (int i = 0; i < numLabels && i < labelsList.size(); i++) {
            String planName = labelsList.get(i);
            PlanDetails pd = plansMap.get(planName);
            if (pd != null) {
                String pType = pd.event_type != null ? pd.event_type.trim().toLowerCase() : "";
                if (pType.contains(cleanEvent) || cleanEvent.contains(pType)) {
                    KeptPlan kp = new KeptPlan();
                    kp.labelIndex = i;
                    kp.planName = planName;
                    kp.details = pd;
                    kp.rawProb = outputScores[0][i];
                    keptPlans.add(kp);
                }
            }
        }

        if (keptPlans.isEmpty()) {
            return Collections.emptyList();
        }

        float sumQ = 0.0f;
        for (KeptPlan kp : keptPlans) {
            kp.q = (float) Math.pow(Math.max(kp.rawProb, 0.0001f), 0.7);
            sumQ += kp.q;
        }
        if (sumQ > 0) {
            for (KeptPlan kp : keptPlans) {
                kp.q /= sumQ;
            }
        }

        KeptPlan bestPlan = keptPlans.get(0);
        for (KeptPlan kp : keptPlans) {
            if (kp.q > bestPlan.q) {
                bestPlan = kp;
            }
        }

        List<KeptPlan> remainingPool = new ArrayList<>(keptPlans);
        remainingPool.remove(bestPlan);

        KeptPlan draw1 = weightedRandomChoice(remainingPool);
        if (draw1 != null) {
            remainingPool.remove(draw1);
        }

        KeptPlan draw2 = weightedRandomChoice(remainingPool);

        KeptPlan goodPlan = (draw1 != null && draw2 != null && draw1.q >= draw2.q) ? draw1 : (draw2 != null ? draw2 : draw1);
        KeptPlan fairPlan = (draw1 != null && draw2 != null && draw1.q >= draw2.q) ? draw2 : draw1;

        if (goodPlan == null) goodPlan = bestPlan;
        if (fairPlan == null) fairPlan = bestPlan;

        List<RecommendationResult> results = new ArrayList<>();
        results.add(createResult("Best match", "#138A36", bestPlan));
        results.add(createResult("Good match", "#7B3FE4", goodPlan));
        results.add(createResult("Fair match", "#6E6D80", fairPlan));

        return results;
    }

    private KeptPlan weightedRandomChoice(List<KeptPlan> pool) {
        if (pool == null || pool.isEmpty()) {
            return null;
        }
        float total = 0.0f;
        for (KeptPlan kp : pool) {
            total += kp.q;
        }
        if (total <= 0.0f) {
            return pool.get(random.nextInt(pool.size()));
        }
        float r = random.nextFloat() * total;
        float curr = 0.0f;
        for (KeptPlan kp : pool) {
            curr += kp.q;
            if (r <= curr) {
                return kp;
            }
        }
        return pool.get(pool.size() - 1);
    }

    private RecommendationResult createResult(String tag, String color, KeptPlan kp) {
        RecommendationResult res = new RecommendationResult();
        res.matchTag = tag;
        res.tagColor = color;
        res.qValue = kp.q;
        res.matchPercent = Math.round(kp.q * 100f);
        res.details = kp.details;
        return res;
    }

    public List<String> getEventsList() {
        return eventsList;
    }

    public List<String> getThemesList() {
        return themesList;
    }

    public List<String> getVenuesList() {
        return venuesList;
    }

    public Map<String, PlanDetails> getPlansMap() {
        return plansMap;
    }
}