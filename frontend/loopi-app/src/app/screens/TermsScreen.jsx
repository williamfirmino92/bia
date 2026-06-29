import { Feather } from '@expo/vector-icons';
import { useContext, useState } from "react";
import { Alert, ScrollView, StyleSheet, Text, TouchableOpacity, View } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import LoopiButton from "../components/LoopiButton";
import LoopiCheckbox from "../components/LoopiCheckbox";
import { AuthContext } from "../context/authContext";
import colors from "../theme/colors";

export default function TermsScreen({ navigation, route }) {
    const [termsAccepted, setTermsAccepted] = useState(false);
    const [notificationsAccepted, setNotificationsAccepted] = useState(false);
    const [isLoading, setIsLoading] = useState(false);

    const { register } = useContext(AuthContext);

    // Dados vindos da RegisterScreen
    const { name, email, password } = route.params ?? {};

    const handleFinish = async () => {
        if (!termsAccepted) {
            Alert.alert(
                "Termos de Uso",
                "Você precisa aceitar os Termos de Uso para criar sua conta."
            );
            return;
        }

        setIsLoading(true);
        try {
            await register(name, email, password);
            navigation.navigate("success");
        } catch (error) {
            const msg = error.response?.status === 409
                ? "Este e-mail já está cadastrado."
                : "Não foi possível criar a conta. Tente novamente.";
            Alert.alert("Erro no cadastro", msg);
        } finally {
            setIsLoading(false);
        }
    };

    return (
        <SafeAreaView style={styles.safeArea}>
            <ScrollView contentContainerStyle={styles.scrollContainer}>

                <View style={styles.headerContainer}>
                    <View style={styles.headerTop}>
                        <TouchableOpacity onPress={() => navigation.goBack()}>
                            <Feather name="chevron-left" size={28} color={colors.FADED_TEXT_COLOR} />
                        </TouchableOpacity>
                        <Text style={styles.headerTitle}>CRIAR CONTA</Text>
                    </View>

                    <View style={styles.progressContainer}>
                        <View style={styles.PreviousProgressDot} />
                        <View style={[styles.progressDot, styles.progressDotActive]} />
                    </View>

                    <Text style={styles.stepText}>PASSO 2 DE 2</Text>
                </View>

                <View style={styles.mainContent}>
                    <Text style={styles.title}>Quase lá!</Text>
                    <Text style={styles.subtitle}>Só mais duas confirmações.</Text>

                    <View style={styles.checkboxGroup}>
                        <LoopiCheckbox
                            text="Li e aceito os Termos de Uso e a Política de Privacidade"
                            isChecked={termsAccepted}
                            onPress={() => setTermsAccepted(!termsAccepted)}
                        />
                        <LoopiCheckbox
                            text="Aceito receber notificações push com o horário de saída"
                            isChecked={notificationsAccepted}
                            onPress={() => setNotificationsAccepted(!notificationsAccepted)}
                        />
                    </View>

                    <Text style={styles.disclaimerText}>
                        Sua localização é usada apenas para detectar saída e chegada. Não compartilhamos seus dados.
                    </Text>

                    <View style={styles.buttonContainer}>
                        <LoopiButton
                            textButton={isLoading ? "Criando conta..." : "Permitir e começar"}
                            disabled={isLoading}
                            onPress={handleFinish}
                        />
                    </View>
                </View>

            </ScrollView>
        </SafeAreaView>
    );
}

const styles = StyleSheet.create({
    safeArea: {
        flex: 1,
        backgroundColor: colors.DARK_PRIMARY,
    },
    scrollContainer: {
        flexGrow: 1,
        paddingHorizontal: 30,
        paddingTop: 20,
        paddingBottom: 40,
    },
    headerContainer: {
        width: "100%",
        marginBottom: 30,
    },
    headerTop: {
        flexDirection: "row",
        alignItems: "center",
        marginBottom: 30,
        marginLeft: -10,
    },
    headerTitle: {
        color: colors.FADED_TEXT_COLOR,
        fontSize: 16,
        fontFamily: "DMSans_400Regular",
        marginLeft: 10,
        letterSpacing: 0.5,
    },
    progressContainer: {
        flexDirection: "row",
        gap: 8,
        marginBottom: 12,
    },
    PreviousProgressDot: {
        height: 8,
        width: 16,
        backgroundColor: "#4f5e19",
        borderRadius: 4,
    },
    progressDot: {
        height: 8,
        width: 16,
        backgroundColor: colors.BORDER,
        borderRadius: 4,
    },
    progressDotActive: {
        width: 32,
        backgroundColor: colors.PRIMARY,
    },
    stepText: {
        color: colors.PRIMARY,
        fontSize: 12,
        fontFamily: "DMSans_700Bold",
        letterSpacing: 1,
    },
    mainContent: {
        flex: 1,
        justifyContent: "flex-start",
    },
    title: {
        color: colors.TEXT_COLOR,
        fontSize: 32,
        fontFamily: "Nunito_900Black",
        marginBottom: 8,
    },
    subtitle: {
        color: colors.TEXT_COLOR,
        opacity: 0.7,
        fontSize: 16,
        fontFamily: "DMSans_400Regular",
        marginBottom: 40,
    },
    checkboxGroup: {
        marginBottom: 30,
    },
    disclaimerText: {
        color: colors.FADED_TEXT_COLOR,
        fontSize: 14,
        fontFamily: "DMSans_400Regular",
        lineHeight: 22,
        marginBottom: 40,
    },
    buttonContainer: {
        marginTop: "auto",
    },
});
