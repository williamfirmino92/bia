import { Feather } from "@expo/vector-icons";
import { useContext } from "react";
import { Alert, ScrollView, StyleSheet, Text, TouchableOpacity, View } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { AuthContext } from "../context/authContext";
import colors from "../theme/colors";

export default function ProfileScreen({ navigation }) {
    const { usuario, logout } = useContext(AuthContext);

    const nome = usuario?.nome ?? "Usuário";
    const email = usuario?.email ?? "";
    const initial = nome.charAt(0).toUpperCase();

    const handleWorkInProgress = () => {
        navigation.navigate("status", {
            mascotState: "construcao",
            title: "Página em Obras",
            description: "Ainda estamos martelando os códigos por aqui. Volte em breve!",
            buttonText: "Entendi",
            action: "goBack",
        });
    };

    const handleLogout = () => {
        Alert.alert("Sair", "Tem certeza que deseja sair da sua conta?", [
            { text: "Cancelar", style: "cancel" },
            {
                text: "Sair",
                style: "destructive",
                onPress: async () => {
                    await logout();
                    navigation.reset({ index: 0, routes: [{ name: "login" }] });
                },
            },
        ]);
    };

    return (
        <SafeAreaView style={styles.safeArea}>
            <View style={styles.header}>
                <Text style={styles.preTitle}>CONTA</Text>
                <Text style={styles.titleText}>Perfil</Text>
            </View>

            <ScrollView style={styles.content} showsVerticalScrollIndicator={false}>
                <View style={styles.userInfoSection}>
                    <View style={styles.avatarContainer}>
                        <Text style={styles.avatarText}>{initial}</Text>
                    </View>

                    <View style={styles.userDetails}>
                        <Text style={styles.userName}>{nome}</Text>
                        <Text style={styles.userEmail}>{email}</Text>
                    </View>

                    <TouchableOpacity>
                        <Text style={styles.editButtonText}>Editar</Text>
                    </TouchableOpacity>
                </View>

                <View style={styles.loopsCard}>
                    <TouchableOpacity
                        style={styles.loopsCardLeft}
                        onPress={() => navigation.navigate("meus_loops")}
                    >
                        <Feather name="smile" size={24} color={colors.PRIMARY} />
                        <View style={styles.loopsCardText}>
                            <Text style={styles.loopsCardTitle}>Meus loops</Text>
                            <Text style={styles.loopsCardSubtitle}>Ver trajetos cadastrados</Text>
                        </View>
                    </TouchableOpacity>

                    <TouchableOpacity onPress={() => navigation.navigate("create_loop")}>
                        <Text style={styles.newLoopText}>+ Novo</Text>
                    </TouchableOpacity>
                </View>

                <View style={styles.optionsList}>
                    <TouchableOpacity style={styles.optionItem} onPress={handleWorkInProgress}>
                        <Feather name="bell" size={20} color={colors.FADED_TEXT_COLOR} style={styles.optionIcon} />
                        <Text style={styles.optionText}>Notificações</Text>
                        <Feather name="chevron-right" size={20} color={colors.FADED_TEXT_COLOR} />
                    </TouchableOpacity>

                    <TouchableOpacity style={styles.optionItem} onPress={handleWorkInProgress}>
                        <Feather name="shield" size={20} color={colors.FADED_TEXT_COLOR} style={styles.optionIcon} />
                        <Text style={styles.optionText}>Privacidade</Text>
                        <Feather name="chevron-right" size={20} color={colors.FADED_TEXT_COLOR} />
                    </TouchableOpacity>

                    <TouchableOpacity style={styles.optionItem} onPress={handleWorkInProgress}>
                        <Feather name="help-circle" size={20} color={colors.FADED_TEXT_COLOR} style={styles.optionIcon} />
                        <Text style={styles.optionText}>Ajuda</Text>
                        <Feather name="chevron-right" size={20} color={colors.FADED_TEXT_COLOR} />
                    </TouchableOpacity>

                    <TouchableOpacity style={[styles.optionItem, { borderBottomWidth: 0 }]} onPress={handleLogout}>
                        <Feather name="log-out" size={20} color={colors.DANGER} style={styles.optionIcon} />
                        <Text style={[styles.optionText, { color: colors.DANGER }]}>Sair</Text>
                    </TouchableOpacity>
                </View>

                <View style={{ height: 100 }} />
            </ScrollView>
        </SafeAreaView>
    );
}

const styles = StyleSheet.create({
    safeArea: {
        flex: 1,
        backgroundColor: colors.DARK_PRIMARY,
    },
    header: {
        paddingHorizontal: 30,
        paddingTop: 30,
        paddingBottom: 20,
    },
    preTitle: {
        color: colors.PRIMARY,
        fontSize: 12,
        fontFamily: "DMSans_700Bold",
        letterSpacing: 1,
        marginBottom: 4,
        textTransform: "uppercase",
    },
    titleText: {
        color: colors.TEXT_COLOR,
        fontSize: 28,
        fontFamily: "Nunito_900Black",
    },
    content: {
        flex: 1,
        paddingHorizontal: 30,
    },
    userInfoSection: {
        flexDirection: "row",
        alignItems: "center",
        marginBottom: 32,
        borderBottomWidth: 1,
        borderBottomColor: colors.BORDER,
        paddingBottom: 24,
    },
    avatarContainer: {
        width: 64,
        height: 64,
        borderRadius: 32,
        backgroundColor: colors.PRIMARY,
        justifyContent: "center",
        alignItems: "center",
        marginRight: 16,
    },
    avatarText: {
        color: colors.DARK_PRIMARY,
        fontSize: 28,
        fontFamily: "Nunito_900Black",
    },
    userDetails: {
        flex: 1,
    },
    userName: {
        color: colors.TEXT_COLOR,
        fontSize: 18,
        fontFamily: "DMSans_700Bold",
        marginBottom: 4,
    },
    userEmail: {
        color: colors.FADED_TEXT_COLOR,
        fontSize: 14,
        fontFamily: "DMSans_400Regular",
    },
    editButtonText: {
        color: colors.PRIMARY,
        fontSize: 14,
        fontFamily: "DMSans_700Bold",
    },
    loopsCard: {
        flexDirection: "row",
        justifyContent: "space-between",
        alignItems: "center",
        backgroundColor: "rgba(200, 241, 53, 0.05)",
        borderWidth: 1,
        borderColor: colors.PRIMARY,
        borderRadius: 16,
        padding: 20,
        marginBottom: 32,
    },
    loopsCardLeft: {
        flexDirection: "row",
        alignItems: "center",
    },
    loopsCardText: {
        marginLeft: 12,
    },
    loopsCardTitle: {
        color: colors.PRIMARY,
        fontSize: 16,
        fontFamily: "DMSans_700Bold",
        marginBottom: 4,
    },
    loopsCardSubtitle: {
        color: colors.FADED_TEXT_COLOR,
        fontSize: 12,
        fontFamily: "DMSans_400Regular",
    },
    newLoopText: {
        color: colors.PRIMARY,
        fontSize: 16,
        fontFamily: "DMSans_700Bold",
    },
    optionsList: {
        backgroundColor: colors.CARD,
        borderRadius: 16,
        borderWidth: 1,
        borderColor: colors.BORDER,
        paddingHorizontal: 20,
    },
    optionItem: {
        flexDirection: "row",
        alignItems: "center",
        paddingVertical: 20,
        borderBottomWidth: 1,
        borderBottomColor: colors.BORDER,
    },
    optionIcon: {
        marginRight: 16,
    },
    optionText: {
        flex: 1,
        color: colors.TEXT_COLOR,
        fontSize: 16,
        fontFamily: "DMSans_400Regular",
    },
});
