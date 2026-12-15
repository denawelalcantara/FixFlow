import { useRouter } from "expo-router";
import { useState } from "react";
import { Image, Pressable, ScrollView, StyleSheet, Text, View } from "react-native";
import type { Service } from "./api";
import { useResource } from "./resource";
import { Alert, Badge, Body, Button, Card, colors, Field, Heading, Icon, Loading, styles } from "./ui";

export function ServiceCard({ service, onPress, own }: { service: Service; onPress: () => void; own?: boolean }) {
  const [failedImage, setFailedImage] = useState("");
  const showImage = service.imageUrl && service.imageUrl !== failedImage;
  return <Pressable accessibilityRole="button" accessibilityLabel={`${own ? "Editar" : "Ver"} ${service.title}`}
    onPress={onPress} style={({ pressed }) => [catalog.card, pressed && styles.pressed]}>
    <View style={catalog.media}>
      {showImage
        ? <Image source={{ uri: service.imageUrl }} resizeMode="cover" style={StyleSheet.absoluteFill}
            onError={() => setFailedImage(service.imageUrl)} />
        : <Icon name="tools" size={39} />}
      {service.category && <View style={catalog.category}><Badge label={service.category} background={colors.white} /></View>}
    </View>
    <View style={catalog.summary}>
      <View style={styles.between}>
        <Text style={[styles.cardTitle, { flex: 1 }]}>{service.title}</Text>
        <Icon name={own ? "pencil-outline" : "chevron-right"} size={20} />
      </View>
      <Text style={styles.body} numberOfLines={2}>{service.description}</Text>
      <View style={styles.between}>
        {own ? <Badge label={service.isActive ? "Activo" : "Pausado"} />
          : <Text style={styles.body}>Por {service.providerName}</Text>}
        {!!service.priceEstimate && <Text style={styles.label}>{service.priceEstimate}</Text>}
      </View>
    </View>
  </Pressable>;
}

export function Catalog({ own = false, preview = false }: { own?: boolean; preview?: boolean }) {
  const { state, reload } = useResource<Service[]>(own ? "/services/mine" : "/services");
  const router = useRouter();
  const [search, setSearch] = useState("");
  const [category, setCategory] = useState("");
  const items = state.status === "ready" ? state.data : [];
  const categories = [...new Set(items.map((item) => item.category).filter(Boolean))];
  const effectiveCategory = categories.includes(category) ? category : "";
  const needle = search.trim().toLocaleLowerCase("es-DO");
  const results = items.filter((item) => (!effectiveCategory || item.category === effectiveCategory) &&
    [item.title, item.description, item.providerName, item.category].some((part) => part?.toLocaleLowerCase("es-DO").includes(needle)));

  return <>
    <Heading title={own ? "Mis servicios" : preview ? "Explorar servicios" : "Catálogo de servicios"}
      subtitle={own ? "Administra los servicios que ofreces a tus clientes." : "Encuentra el servicio técnico que necesitas."} />
    {own && <Button label="Publicar nuevo servicio" variant="accent" onPress={() => router.push("/service/editor")} />}
    {!preview && <Field label="Buscar servicios" placeholder="Servicio, categoría o prestador" value={search} onChangeText={setSearch} />}
    {!preview && categories.length > 0 && <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={{ gap: 8 }}>
      {["", ...categories].map((item) => <Pressable key={item}
        accessibilityRole="button" accessibilityState={{ selected: effectiveCategory === item }} onPress={() => setCategory(item)}
        style={[catalog.chip, effectiveCategory === item && { backgroundColor: colors.primary }]}>
        <Text style={[styles.label, effectiveCategory === item && { color: colors.white }]}>{item || "Todas"}</Text>
      </Pressable>)}
    </ScrollView>}
    {state.status === "loading" && <Loading />}
    {state.status === "error" && <><Alert message={state.message} /><Button label="Reintentar" variant="outline" onPress={reload} /></>}
    {state.status === "ready" && results.length === 0 && <Card>
      <Icon name="magnify" />
      <Text style={styles.cardTitle}>{items.length ? "No hay coincidencias" : "Aún no hay servicios"}</Text>
      <Body>{items.length ? "Prueba otro término o cambia la categoría." : own ? "Publica un servicio para mostrarlo aquí." : "Cuando se publiquen servicios activos, aparecerán aquí."}</Body>
    </Card>}
    {(preview ? results.slice(0, 3) : results).map((service) => <ServiceCard key={service.id} service={service} own={own}
      onPress={() => router.push(own
        ? { pathname: "/service/editor", params: { id: service.id } }
        : { pathname: "/service/[id]", params: { id: service.id } })} />)}
    {preview && results.length > 3 && <Button label="Ver catálogo completo" variant="outline" onPress={() => router.push("/catalog")} />}
  </>;
}

const catalog = StyleSheet.create({
  card: { borderRadius: 16, borderWidth: 1, borderColor: colors.border, overflow: "hidden", backgroundColor: colors.white },
  media: { height: 144, backgroundColor: colors.tint, alignItems: "center", justifyContent: "center" },
  category: { position: "absolute", top: 10, left: 10 },
  summary: { padding: 16, gap: 6 },
  chip: { minHeight: 44, paddingHorizontal: 14, justifyContent: "center", borderWidth: 1, borderColor: colors.border, borderRadius: 24, backgroundColor: colors.white },
});
