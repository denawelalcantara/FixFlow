import { useRef, useState } from "react";
import { Pressable, Text } from "react-native";
import { entityPath, errorMessage, type ServiceRequest } from "./api";
import { useSession } from "./session";
import { Alert, Badge, Body, Button, Card, colors, displayDate, Field, Icon, styles } from "./ui";

const methods = ["Efectivo", "Transferencia", "Tarjeta"] as const;

export function DemoPayment({ item, client, onChange }: { item: ServiceRequest; client: boolean; onChange: () => void }) {
  const { request } = useSession();
  const [method, setMethod] = useState<(typeof methods)[number]>("Efectivo");
  const [reference, setReference] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const submitting = useRef(false);

  async function submit() {
    if (submitting.current) return;
    submitting.current = true;
    setBusy(true);
    setError("");
    try {
      const payment = `${entityPath("requests", item.id)}/payment`;
      if (client) await request(payment, { method: "POST", body: { method, reference: reference.trim() } });
      else await request(`${payment}/confirm`, { method: "PATCH" });
      onChange();
    } catch (failure) {
      setError(errorMessage(failure));
    } finally {
      submitting.current = false;
      setBusy(false);
    }
  }

  return <Card>
    <Text style={styles.cardTitle}>Pago de demostración</Text>
    <Body>Este registro no cobra dinero. No escribas datos bancarios ni números de tarjeta.</Body>
    {error !== "" && <Alert message={error} />}
    {item.paymentMethod ? <>
      <Badge label={item.paymentConfirmedAt ? "Confirmado" : "Por confirmar"} />
      <Body>Método: {item.paymentMethod}</Body>
      <Body>Referencia: {item.paymentReference}</Body>
      {item.paymentConfirmedAt && <Body>Confirmado el {displayDate(item.paymentConfirmedAt)}</Body>}
      {!client && !item.paymentConfirmedAt && <Button label="Confirmar registro" busy={busy} onPress={() => void submit()} />}
    </> : client ? <>
      <Text style={styles.label}>Elige cómo registrar el pago</Text>
      {methods.map((option) => <Pressable key={option} accessibilityRole="radio" accessibilityState={{ checked: method === option }}
        onPress={() => setMethod(option)} style={[styles.card, styles.between, method === option && { backgroundColor: colors.tint }]}>
        <Text style={styles.label}>{option}</Text>
        <Icon name={method === option ? "radiobox-marked" : "radiobox-blank"} />
      </Pressable>)}
      <Field label="Referencia ficticia (opcional)" value={reference} onChangeText={setReference} maxLength={80} />
      <Button label="Registrar pago de demostración" variant="accent" busy={busy} onPress={() => void submit()} />
    </> : <Body>El cliente todavía no ha registrado el pago.</Body>}
  </Card>;
}
