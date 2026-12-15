module.exports = {
  name: "FixFlow Expo",
  slug: "fixflow",
  scheme: "fixflow-dev",
  version: "1.0.0",
  icon: "./assets/icon.png",
  orientation: "portrait",
  userInterfaceStyle: "light",
  android: {
    package: "com.aistudio.fixflow.mxkqwz.expo",
  },
  plugins: [
    "expo-router",
    "expo-secure-store",
    ["expo-dev-client", { toolsButton: false }],
    "expo-notifications",
  ],
};
