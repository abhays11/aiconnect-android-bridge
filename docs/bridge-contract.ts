/**
 * JS -> Android bridge contract.
 * Mirrored in Kotlin as BridgeMessage (sealed interface). If the AI Connect
 * SDK adds an event, add it here first, then in BridgeMessage.parse, then a test.
 */
export type BridgeMessage =
  | { type: "ready" }
  | { type: "error"; code: string; message: string }
  | { type: "openExternal"; url: `https://${string}` };

export interface AndroidBridge {
  postMessage(json: string): void;
}

declare global {
  interface Window {
    AndroidBridge?: AndroidBridge;
  }
}

export function postToAndroid(message: BridgeMessage): void {
  window.AndroidBridge?.postMessage(JSON.stringify(message));
}
