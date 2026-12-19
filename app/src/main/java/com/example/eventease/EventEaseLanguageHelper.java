package com.example.eventease;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import java.util.HashMap;
import java.util.Map;

/**
 * Helper class managing multi-language localization (App Language Selection).
 * Supports English (US), English (UK), Urdu, Arabic, Spanish, French, and German.
 */
public class EventEaseLanguageHelper {

    public static final String PREF_NAME = "EventEaseLanguagePrefs";
    public static final String KEY_LANGUAGE = "selected_language_code";

    public static final String LANG_ENGLISH_US = "en";
    public static final String LANG_ENGLISH_UK = "en-GB";
    public static final String LANG_URDU = "ur";
    public static final String LANG_ARABIC = "ar";
    public static final String LANG_SPANISH = "es";
    public static final String LANG_FRENCH = "fr";
    public static final String LANG_GERMAN = "de";

    public static final String[] SUPPORTED_LANG_CODES = new String[]{
            LANG_ENGLISH_US,
            LANG_ENGLISH_UK,
            LANG_URDU,
            LANG_ARABIC,
            LANG_SPANISH,
            LANG_FRENCH,
            LANG_GERMAN
    };

    public static final String[] SUPPORTED_LANG_NAMES = new String[]{
            "🇺🇸  English (US)",
            "🇬🇧  English (UK)",
            "🇵🇰  Urdu (اردو)",
            "🇸🇦  Arabic (العربية)",
            "🇪🇸  Spanish (Español)",
            "🇫🇷  French (Français)",
            "🇩🇪  German (Deutsch)"
    };

    private static final Map<String, Map<String, String>> TRANSLATIONS = new HashMap<>();

    static {
        // --- URDU ---
        Map<String, String> ur = new HashMap<>();
        ur.put("Hello, ", "سلام، ");
        ur.put("Create New Event", "نیا ایونٹ بنائیں");
        ur.put("User Profile", "صارف کا پروفائل");
        ur.put("Edit Profile", "پروفائل تبدیل کریں");
        ur.put("Settings", "سیٹنگز");
        ur.put("App Preferences", "ایپ کی ترجیحات");
        ur.put("Default Currency", "ایپ کی کرنسی");
        ur.put("App Currency", "ایپ کی کرنسی");
        ur.put("Push Notifications", "نوٹیفیکیشنز");
        ur.put("Dark Mode", "ڈارک موڈ");
        ur.put("App Language", "ایپ کی زبان");
        ur.put("Security & Account", "سیکیورٹی اور اکاؤنٹ");
        ur.put("Biometric / Fingerprint Lock", "بایومیٹرک / فنگر پرنٹ لاک");
        ur.put("Change Password", "پاس ورڈ تبدیل کریں");
        ur.put("Legal & Info", "قانونی معلومات");
        ur.put("Privacy Policy", "پرائیویسی پالیسی");
        ur.put("About EventEase", "ایونٹ ایز کے بارے میں");
        ur.put("Logout", "لاگ آؤٹ");
        ur.put("Home", "ہوم");
        ur.put("Events", "ایونٹس");
        ur.put("AI Plan", "اے آئی پلان");
        ur.put("Venues", "مقامات");
        ur.put("Profile", "پروفائل");
        ur.put("Name", "نام");
        ur.put("Email", "ای میل");
        ur.put("Phone", "فون");
        ur.put("All", "سب");
        ur.put("Upcoming", "آنے والے");
        ur.put("Completed", "مکمل");
        ur.put("Favorites", "پسندیدہ");
        ur.put("Capacity", "گنجائش");
        ur.put("Price", "قیمت");
        ur.put("Recommend Plans", "اے آئی پلان تجویز کریں");
        ur.put("View Details", "تفصیلات دیکھیں");
        ur.put("Edit", "ترمیم");
        ur.put("Delete", "حذف کریں");
        ur.put("Add Event", "ایونٹ شامل کریں");
        ur.put("Search venues...", "مقامات تلاش کریں...");
        ur.put("See All", "سب دیکھیں");
        ur.put("Event Categories", "ایونٹ کی اقسام");
        ur.put("Select Event Type", "ایونٹ کی قسم منتخب کریں");
        ur.put("Select Theme", "تھیم منتخب کریں");
        ur.put("Select Venue Style", "مقام کا انداز منتخب کریں");
        ur.put("Photographers", "فوٹوگرافرز");
        ur.put("Caterers", "کیٹرنگ");
        ur.put("Decorators", "ڈیکوریٹرز");
        ur.put("DJs & Sound", "ڈی جے اور ساؤنڈ");
        ur.put("Vendor Marketplace", "وینڈر مارکیٹ پلیس");
        ur.put("Direct Call", "براہ راست کال");
        ur.put("WhatsApp Book", "واٹس ایپ پر بکنگ");
        TRANSLATIONS.put(LANG_URDU, ur);

        // --- ARABIC ---
        Map<String, String> ar = new HashMap<>();
        ar.put("Hello, ", "مرحباً، ");
        ar.put("Create New Event", "إنشاء حدث جديد");
        ar.put("User Profile", "ملف المستخدم");
        ar.put("Edit Profile", "تعديل الملف الشخصي");
        ar.put("Settings", "الإعدادات");
        ar.put("App Preferences", "تفضيلات التطبيق");
        ar.put("Default Currency", "العملة الافتراضية");
        ar.put("App Currency", "عملة التطبيق");
        ar.put("Push Notifications", "الإشعارات");
        ar.put("Dark Mode", "الوضع الداكن");
        ar.put("App Language", "لغة التطبيق");
        ar.put("Security & Account", "الأمان والحساب");
        ar.put("Biometric / Fingerprint Lock", "القفل بالبصمة / البيومتري");
        ar.put("Change Password", "تغيير كلمة المرور");
        ar.put("Legal & Info", "المعلومات القانونية");
        ar.put("Privacy Policy", "سياسة الخصوصية");
        ar.put("About EventEase", "عن إيفينت إيز");
        ar.put("Logout", "تسجيل الخروج");
        ar.put("Home", "الرئيسية");
        ar.put("Events", "الفعاليات");
        ar.put("AI Plan", "خطة الذكاء الاصطناعي");
        ar.put("Venues", "الأماكن");
        ar.put("Profile", "الملف الشخصي");
        ar.put("Name", "الاسم");
        ar.put("Email", "البريد الإلكتروني");
        ar.put("Phone", "الهاتف");
        ar.put("All", "الكل");
        ar.put("Upcoming", "القادمة");
        ar.put("Completed", "المكتملة");
        ar.put("Favorites", "المفضلة");
        ar.put("Capacity", "السعة");
        ar.put("Price", "السعر");
        ar.put("Recommend Plans", "توصية بالخطط");
        ar.put("View Details", "عرض التفاصيل");
        ar.put("Edit", "تعديل");
        ar.put("Delete", "حذف");
        ar.put("Add Event", "إضافة حدث");
        ar.put("Search venues...", "البحث عن الأماكن...");
        ar.put("See All", "عرض الكل");
        ar.put("Event Categories", "فئات الفعاليات");
        ar.put("Select Event Type", "حدد نوع الفعالية");
        ar.put("Select Theme", "حدد الثيم");
        ar.put("Select Venue Style", "حدد نمط المكان");
        ar.put("Photographers", "المصورون");
        ar.put("Caterers", "خدمات الضيافة");
        ar.put("Decorators", "المصممون والديكور");
        ar.put("DJs & Sound", "الدي جي والصوتيات");
        ar.put("Vendor Marketplace", "سوق الموردين");
        ar.put("Direct Call", "اتصال مباشر");
        ar.put("WhatsApp Book", "حجز عبر الواتساب");
        TRANSLATIONS.put(LANG_ARABIC, ar);

        // --- SPANISH ---
        Map<String, String> es = new HashMap<>();
        es.put("Hello, ", "Hola, ");
        es.put("Create New Event", "Crear Nuevo Evento");
        es.put("User Profile", "Perfil de Usuario");
        es.put("Edit Profile", "Editar Perfil");
        es.put("Settings", "Ajustes");
        es.put("App Preferences", "Preferencias de la Aplicación");
        es.put("Default Currency", "Moneda Predeterminada");
        es.put("App Currency", "Moneda de la Aplicación");
        es.put("Push Notifications", "Notificaciones Push");
        es.put("Dark Mode", "Modo Oscuro");
        es.put("App Language", "Idioma de la Aplicación");
        es.put("Security & Account", "Seguridad y Cuenta");
        es.put("Biometric / Fingerprint Lock", "Bloqueo Biométrico / Huella");
        es.put("Change Password", "Cambiar Contraseña");
        es.put("Legal & Info", "Legal e Información");
        es.put("Privacy Policy", "Política de Privacidad");
        es.put("About EventEase", "Acerca de EventEase");
        es.put("Logout", "Cerrar Sesión");
        es.put("Home", "Inicio");
        es.put("Events", "Eventos");
        es.put("AI Plan", "Plan IA");
        es.put("Venues", "Lugares");
        es.put("Profile", "Perfil");
        es.put("Name", "Nombre");
        es.put("Email", "Correo electrónico");
        es.put("Phone", "Teléfono");
        es.put("All", "Todos");
        es.put("Upcoming", "Próximos");
        es.put("Completed", "Completados");
        es.put("Favorites", "Favoritos");
        es.put("Capacity", "Capacidad");
        es.put("Price", "Precio");
        es.put("Recommend Plans", "Recomendar Planes");
        es.put("View Details", "Ver Detalles");
        es.put("Edit", "Editar");
        es.put("Delete", "Eliminar");
        es.put("Add Event", "Añadir Evento");
        es.put("Search venues...", "Buscar lugares...");
        es.put("See All", "Ver Todo");
        es.put("Event Categories", "Categorías de Eventos");
        es.put("Select Event Type", "Seleccionar Tipo de Evento");
        es.put("Select Theme", "Seleccionar Tema");
        es.put("Select Venue Style", "Seleccionar Estilo de Lugar");
        es.put("Photographers", "Fotógrafos");
        es.put("Caterers", "Catering");
        es.put("Decorators", "Decoradores");
        es.put("DJs & Sound", "DJs y Sonido");
        es.put("Vendor Marketplace", "Mercado de Proveedores");
        es.put("Direct Call", "Llamada Directa");
        es.put("WhatsApp Book", "Reservar por WhatsApp");
        TRANSLATIONS.put(LANG_SPANISH, es);

        // --- FRENCH ---
        Map<String, String> fr = new HashMap<>();
        fr.put("Hello, ", "Bonjour, ");
        fr.put("Create New Event", "Créer un Événement");
        fr.put("User Profile", "Profil Utilisateur");
        fr.put("Edit Profile", "Modifier le Profil");
        fr.put("Settings", "Paramètres");
        fr.put("App Preferences", "Préférences de l'Application");
        fr.put("Default Currency", "Devise par Défaut");
        fr.put("App Currency", "Devise de l'Application");
        fr.put("Push Notifications", "Notifications Push");
        fr.put("Dark Mode", "Mode Sombre");
        fr.put("App Language", "Langue de l'Application");
        fr.put("Security & Account", "Sécurité et Compte");
        fr.put("Biometric / Fingerprint Lock", "Verrouillage Biométrique / Empreinte");
        fr.put("Change Password", "Changer le Mot de Passe");
        fr.put("Legal & Info", "Mentions Légales");
        fr.put("Privacy Policy", "Politique de Confidentialité");
        fr.put("About EventEase", "À Propos de EventEase");
        fr.put("Logout", "Déconnexion");
        fr.put("Home", "Accueil");
        fr.put("Events", "Événements");
        fr.put("AI Plan", "Plan IA");
        fr.put("Venues", "Lieux");
        fr.put("Profile", "Profil");
        fr.put("Name", "Nom");
        fr.put("Email", "E-mail");
        fr.put("Phone", "Téléphone");
        fr.put("All", "Tous");
        fr.put("Upcoming", "À venir");
        fr.put("Completed", "Terminés");
        fr.put("Favorites", "Favoris");
        fr.put("Capacity", "Capacité");
        fr.put("Price", "Prix");
        fr.put("Recommend Plans", "Recommander des Plans");
        fr.put("View Details", "Voir les Détails");
        fr.put("Edit", "Modifier");
        fr.put("Delete", "Supprimer");
        fr.put("Add Event", "Ajouter un Événement");
        fr.put("Search venues...", "Rechercher des lieux...");
        fr.put("See All", "Voir Tout");
        fr.put("Event Categories", "Catégories d'Événements");
        fr.put("Select Event Type", "Sélectionner le Type d'Événement");
        fr.put("Select Theme", "Sélectionner le Thème");
        fr.put("Select Venue Style", "Sélectionner le Style de Lieu");
        fr.put("Photographers", "Photographes");
        fr.put("Caterers", "Traiteurs");
        fr.put("Decorators", "Décorateurs");
        fr.put("DJs & Sound", "DJs et Son");
        fr.put("Vendor Marketplace", "Marché des Prestataires");
        fr.put("Direct Call", "Appel Direct");
        fr.put("WhatsApp Book", "Réserver sur WhatsApp");
        TRANSLATIONS.put(LANG_FRENCH, fr);

        // --- GERMAN ---
        Map<String, String> de = new HashMap<>();
        de.put("Hello, ", "Hallo, ");
        de.put("Create New Event", "Neues Event Erstellen");
        de.put("User Profile", "Benutzerprofil");
        de.put("Edit Profile", "Profil Bearbeiten");
        de.put("Settings", "Einstellungen");
        de.put("App Preferences", "App-Einstellungen");
        de.put("Default Currency", "Standardwährung");
        de.put("App Currency", "App-Währung");
        de.put("Push Notifications", "Push-Benachrichtigungen");
        de.put("Dark Mode", "Dunkelmodus");
        de.put("App Language", "App-Sprache");
        de.put("Security & Account", "Sicherheit & Konto");
        de.put("Biometric / Fingerprint Lock", "Biometrie- / Fingerabdruck-Sperre");
        de.put("Change Password", "Passwort Ändern");
        de.put("Legal & Info", "Rechtliches & Info");
        de.put("Privacy Policy", "Datenschutz-Bestimmungen");
        de.put("About EventEase", "Über EventEase");
        de.put("Logout", "Abmelden");
        de.put("Home", "Startseite");
        de.put("Events", "Events");
        de.put("AI Plan", "KI-Plan");
        de.put("Venues", "Veranstaltungsorte");
        de.put("Profile", "Profil");
        de.put("Name", "Name");
        de.put("Email", "E-Mail");
        de.put("Phone", "Telefon");
        de.put("All", "Alle");
        de.put("Upcoming", "Kommend");
        de.put("Completed", "Abgeschlossen");
        de.put("Favorites", "Favoriten");
        de.put("Capacity", "Kapazität");
        de.put("Price", "Preis");
        de.put("Recommend Plans", "Pläne Empfehlen");
        de.put("View Details", "Details Anzeigen");
        de.put("Edit", "Bearbeiten");
        de.put("Delete", "Löschen");
        de.put("Add Event", "Event Hinzufügen");
        de.put("Search venues...", "Veranstaltungsorte suchen...");
        de.put("See All", "Alle Anzeigen");
        de.put("Event Categories", "Event-Kategorien");
        de.put("Select Event Type", "Event-Typ Auswählen");
        de.put("Select Theme", "Thema Auswählen");
        de.put("Select Venue Style", "Stil Auswählen");
        de.put("Photographers", "Fotografen");
        de.put("Caterers", "Catering");
        de.put("Decorators", "Dekorateure");
        de.put("DJs & Sound", "DJs & Sound");
        de.put("Vendor Marketplace", "Anbieter-Marktplatz");
        de.put("Direct Call", "Direktanruf");
        de.put("WhatsApp Book", "Über WhatsApp buchen");
        TRANSLATIONS.put(LANG_GERMAN, de);
    }

    private EventEaseLanguageHelper() {
    }

    public static void applySavedLanguage(Context context) {
        if (context == null) return;
        String langCode = getSavedLanguage(context);
        applyLanguage(context, langCode);
    }

    public static void applyLanguage(Context context, String langCode) {
        if (context == null || langCode == null) return;
        try {
            SharedPreferences.Editor editor = context.getApplicationContext()
                    .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit();
            editor.putString(KEY_LANGUAGE, langCode);
            editor.apply();

            LocaleListCompat appLocales = LocaleListCompat.forLanguageTags(langCode);
            AppCompatDelegate.setApplicationLocales(appLocales);
        } catch (Exception ignored) {
        }
    }

    public static String getSavedLanguage(Context context) {
        if (context == null) return LANG_ENGLISH_US;
        try {
            SharedPreferences prefs = context.getApplicationContext()
                    .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            return prefs.getString(KEY_LANGUAGE, LANG_ENGLISH_US);
        } catch (Exception e) {
            return LANG_ENGLISH_US;
        }
    }

    public static String getLanguageDisplayName(Context context) {
        String langCode = getSavedLanguage(context);
        for (int i = 0; i < SUPPORTED_LANG_CODES.length; i++) {
            if (SUPPORTED_LANG_CODES[i].equalsIgnoreCase(langCode)) {
                return SUPPORTED_LANG_NAMES[i];
            }
        }
        return "🇺🇸  English (US)";
    }

    /**
     * Translates the given English text to the currently saved app language.
     * If no translation exists or language is English, returns the original text.
     */
    public static String tr(Context context, String englishText) {
        if (englishText == null || context == null) return englishText;
        String langCode = getSavedLanguage(context);
        if (LANG_ENGLISH_US.equalsIgnoreCase(langCode) || LANG_ENGLISH_UK.equalsIgnoreCase(langCode)) {
            return englishText;
        }

        Map<String, String> map = TRANSLATIONS.get(langCode);
        if (map != null && map.containsKey(englishText)) {
            return map.get(englishText);
        }
        return englishText;
    }
}
