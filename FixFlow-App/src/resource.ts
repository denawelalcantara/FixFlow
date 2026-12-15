import { useFocusEffect } from "expo-router";
import { useCallback, useState } from "react";
import { errorMessage } from "./api";
import { useSession } from "./session";

export function useResource<T>(path: string) {
  const { request } = useSession();
  const [state, setState] = useState<
    { status: "loading" } | { status: "error"; message: string } | { status: "ready"; data: T }
  >({ status: "loading" });
  const [version, setVersion] = useState(0);
  const reload = () => setVersion((current) => current + 1);

  useFocusEffect(useCallback(() => {
    let focused = true;
    setState({ status: "loading" });
    request<T>(path).then(
      (data) => { if (focused) setState({ status: "ready", data }); },
      (error) => { if (focused) setState({ status: "error", message: errorMessage(error) }); },
    );
    return () => { focused = false; };
  }, [path, request, version]));

  return { state, reload };
}
