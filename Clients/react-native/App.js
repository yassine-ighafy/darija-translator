import React, { useState } from "react";
import {
    SafeAreaView,
    StyleSheet,
    Text,
    TextInput,
    TouchableOpacity,
    View,
    ActivityIndicator,
    ScrollView,
    Platform,
    StatusBar,
    KeyboardAvoidingView,
    Keyboard,
} from "react-native";

const PC_IP = "192.168.11.209";
const WILD_FLY_PORT = 8080; // Change to 8081 only if WildFly HTTP port is 8081

const API_URL = `http://${PC_IP}:${WILD_FLY_PORT}/darija-translator/api/translate`;

const DEFAULT_USER = "IGH";
const DEFAULT_PASS = "123";

function buildBasicAuth(user, pass) {
    const raw = `${user}:${pass}`;
    if (typeof globalThis.btoa === "function") {
        return "Basic " + globalThis.btoa(raw);
    }
    const chars =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/=";
    let output = "";
    for (let i = 0; i < raw.length; i += 3) {
        const c1 = raw.charCodeAt(i);
        const c2 = i + 1 < raw.length ? raw.charCodeAt(i + 1) : NaN;
        const c3 = i + 2 < raw.length ? raw.charCodeAt(i + 2) : NaN;
        const e1 = c1 >> 2;
        const e2 = ((c1 & 3) << 4) | (isNaN(c2) ? 0 : c2 >> 4);
        const e3 = isNaN(c2) ? 64 : ((c2 & 15) << 2) | (isNaN(c3) ? 0 : c3 >> 6);
        const e4 = isNaN(c3) ? 64 : c3 & 63;
        output +=
            chars.charAt(e1) + chars.charAt(e2) + chars.charAt(e3) + chars.charAt(e4);
    }
    return "Basic " + output;
}

export default function App() {
    // Login -> Translator state
    const [username, setUsername] = useState(DEFAULT_USER);
    const [password, setPassword] = useState(DEFAULT_PASS);
    const [isAuthenticated, setIsAuthenticated] = useState(false);
    const [authLoading, setAuthLoading] = useState(false);
    const [authError, setAuthError] = useState("");

    // Translation state
    const [text, setText] = useState("Where is the nearest bus stop?");
    const [translatedText, setTranslatedText] = useState("");
    const [translateError, setTranslateError] = useState("");
    const [translating, setTranslating] = useState(false);

    const handleLogin = async () => {
        Keyboard.dismiss();
        const cleanUser = username.trim();
        if (!cleanUser || !password) {
            setAuthError("3afak dkhl Username w Password.");
            return;
        }

        setAuthLoading(true);
        setAuthError("");

        try {
            const response = await fetch(API_URL, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json; charset=UTF-8",
                    Authorization: buildBasicAuth(cleanUser, password),
                },
                body: JSON.stringify({ text: "ping" }),
            });

            if (response.status === 401) {
                setAuthError("Username ou Password incorrect (401 Unauthorized).");
                return;
            }

            if (!response.ok) {
                throw new Error(`HTTP ${response.status}`);
            }

            setUsername(cleanUser);
            setIsAuthenticated(true);
            setTranslatedText("");
            setTranslateError("");
        } catch (err) {
            setAuthError("Impossible de joindre le serveur: " + err.message);
        } finally {
            setAuthLoading(false);
        }
    };

    const handleLogout = () => {
        Keyboard.dismiss();
        setIsAuthenticated(false);
        setPassword("");
        setTranslatedText("");
        setTranslateError("");
        setAuthError("");
    };

    const handleTranslate = async () => {
        Keyboard.dismiss();
        const trimmed = text.trim();
        if (!trimmed) {
            setTranslateError("Please enter some text before translating.");
            setTranslatedText("");
            return;
        }

        setTranslating(true);
        setTranslateError("");
        setTranslatedText("");

        try {
            const response = await fetch(API_URL, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json; charset=UTF-8",
                    Authorization: buildBasicAuth(username, password),
                },
                body: JSON.stringify({ text: trimmed }),
            });

            if (response.status === 401) {
                handleLogout();
                setAuthError("Session expirée ou identifiants invalides (401).");
                return;
            }

            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.error || `HTTP ${response.status}`);
            }

            setTranslatedText(data.translatedText || "");
        } catch (err) {
            setTranslateError("Mochkil f l-appel: " + err.message);
        } finally {
            setTranslating(false);
        }
    };

    return (
        <SafeAreaView style={styles.container}>
            <StatusBar barStyle="dark-content" backgroundColor="#f1f5f9" />
            <KeyboardAvoidingView
                style={styles.flex}
                behavior={Platform.OS === "ios" ? "padding" : "height"}
            >
                <ScrollView
                    contentContainerStyle={styles.content}
                    keyboardShouldPersistTaps="handled"
                >
                    {!isAuthenticated ? (
                        /* ---------------- SCREEN 1: LOGIN ---------------- */
                        <View style={styles.card}>
                            <Text style={styles.title}>Connexion</Text>
                            <Text style={styles.subtitle}>
                                Application mobile — connectez-vous pour traduire en Darija.
                            </Text>

                            <Text style={styles.label}>Username</Text>
                            <TextInput
                                style={styles.singleInput}
                                value={username}
                                onChangeText={setUsername}
                                autoCapitalize="none"
                                autoCorrect={false}
                                placeholder="Username"
                            />

                            <Text style={styles.label}>Password</Text>
                            <TextInput
                                style={styles.singleInput}
                                value={password}
                                onChangeText={setPassword}
                                secureTextEntry
                                placeholder="Password"
                            />

                            <TouchableOpacity
                                style={[styles.button, authLoading && styles.buttonDisabled]}
                                onPress={handleLogin}
                                disabled={authLoading}
                            >
                                {authLoading ? (
                                    <ActivityIndicator color="#ffffff" />
                                ) : (
                                    <Text style={styles.buttonText}>Se connecter</Text>
                                )}
                            </TouchableOpacity>

                            {authError ? (
                                <View style={[styles.box, styles.errorBox]}>
                                    <Text style={styles.errorText}>{authError}</Text>
                                </View>
                            ) : null}
                        </View>
                    ) : (
                        /* ---------------- SCREEN 2: TRANSLATOR ---------------- */
                        <View>
                            <View style={styles.topBar}>
                                <Text style={styles.title}>Darija Translator</Text>
                                <TouchableOpacity style={styles.logoutBtn} onPress={handleLogout}>
                                    <Text style={styles.logoutText}>Déconnexion</Text>
                                </TouchableOpacity>
                            </View>

                            <Text style={styles.sessionBadge}>Connecté : {username}</Text>

                            <Text style={styles.label}>Texte source :</Text>
                            <TextInput
                                style={styles.input}
                                multiline
                                numberOfLines={4}
                                value={text}
                                onChangeText={setText}
                                placeholder="Ktb texte hna..."
                            />

                            <TouchableOpacity
                                style={[styles.button, translating && styles.buttonDisabled]}
                                onPress={handleTranslate}
                                disabled={translating}
                            >
                                {translating ? (
                                    <ActivityIndicator color="#ffffff" />
                                ) : (
                                    <Text style={styles.buttonText}>Traduire en Darija</Text>
                                )}
                            </TouchableOpacity>

                            {translateError ? (
                                <View style={[styles.box, styles.errorBox]}>
                                    <Text style={styles.errorText}>{translateError}</Text>
                                </View>
                            ) : null}

                            {translatedText ? (
                                <View style={styles.box}>
                                    <Text style={styles.resultLabel}>Darija :</Text>
                                    <Text style={styles.resultText}>{translatedText}</Text>
                                </View>
                            ) : null}
                        </View>
                    )}
                </ScrollView>
            </KeyboardAvoidingView>
        </SafeAreaView>
    );
}

const styles = StyleSheet.create({
    flex: {
        flex: 1,
    },
    container: {
        flex: 1,
        backgroundColor: "#f1f5f9",
    },
    content: {
        flexGrow: 1,
        justifyContent: "center",
        padding: 20,
    },
    card: {
        backgroundColor: "#ffffff",
        borderColor: "#cbd5e1",
        borderWidth: 1,
        borderRadius: 14,
        padding: 22,
    },
    topBar: {
        flexDirection: "row",
        alignItems: "center",
        justifyContent: "space-between",
        marginBottom: 8,
    },
    title: {
        fontSize: 22,
        fontWeight: "700",
        color: "#0f172a",
    },
    subtitle: {
        fontSize: 14,
        color: "#64748b",
        marginTop: 4,
        marginBottom: 18,
    },
    sessionBadge: {
        fontSize: 13,
        fontWeight: "600",
        color: "#0d9488",
        marginBottom: 14,
    },
    logoutBtn: {
        backgroundColor: "#e2e8f0",
        paddingHorizontal: 12,
        paddingVertical: 6,
        borderRadius: 8,
    },
    logoutText: {
        fontSize: 13,
        fontWeight: "700",
        color: "#0f172a",
    },
    label: {
        fontSize: 14,
        fontWeight: "600",
        color: "#334155",
        marginBottom: 6,
    },
    singleInput: {
        backgroundColor: "#ffffff",
        borderColor: "#cbd5e1",
        borderWidth: 1,
        borderRadius: 10,
        padding: 11,
        fontSize: 15,
        marginBottom: 14,
        color: "#0f172a",
    },
    input: {
        backgroundColor: "#ffffff",
        borderColor: "#cbd5e1",
        borderWidth: 1,
        borderRadius: 10,
        padding: 12,
        fontSize: 15,
        minHeight: 100,
        textAlignVertical: "top",
        color: "#0f172a",
    },
    button: {
        backgroundColor: "#0d9488",
        paddingVertical: 14,
        borderRadius: 10,
        alignItems: "center",
        marginTop: 12,
    },
    buttonDisabled: {
        opacity: 0.65,
    },
    buttonText: {
        color: "#ffffff",
        fontSize: 16,
        fontWeight: "700",
    },
    box: {
        marginTop: 18,
        backgroundColor: "#ffffff",
        borderColor: "#cbd5e1",
        borderWidth: 1,
        borderRadius: 10,
        padding: 14,
    },
    errorBox: {
        backgroundColor: "#fef2f2",
        borderColor: "#fca5a5",
    },
    errorText: {
        color: "#b91c1c",
        fontSize: 14,
    },
    resultLabel: {
        fontSize: 13,
        fontWeight: "700",
        color: "#0d9488",
        marginBottom: 6,
    },
    resultText: {
        fontSize: 17,
        color: "#0f172a",
        lineHeight: 26,
    },
});
