import { renderHook, waitFor } from "@testing-library/react";
import { useLoad } from "./hooks";

test("loads data and exposes it to the caller", async () => {
  const { result } = renderHook(() => useLoad(async () => ["Spice Garden"], "restaurants"));
  await waitFor(() => expect(result.current.loading).toBe(false));
  expect(result.current.data).toEqual(["Spice Garden"]);
  expect(result.current.error).toBe("");
});

test("reports a failed request", async () => {
  const { result } = renderHook(() => useLoad(async () => { throw new Error("Offline"); }, "error"));
  await waitFor(() => expect(result.current.error).toBe("Offline"));
  expect(result.current.loading).toBe(false);
});
