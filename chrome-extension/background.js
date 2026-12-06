chrome.runtime.onInstalled.addListener(() => {
  chrome.contextMenus.create({
    id: "translate-to-darija",
    title: "Translate \"%s\" to Moroccan Darija",
    contexts: ["selection"]
  });

  chrome.sidePanel.setPanelBehavior({ openPanelOnActionClick: true });
});

async function copySelectionToClipboard(tabId, textToCopy) {
  if (!tabId) return;

  try {
    await chrome.scripting.executeScript({
      target: { tabId },
      func: async (text) => {
        try {
          if (navigator.clipboard && navigator.clipboard.writeText) {
            await navigator.clipboard.writeText(text);
            return;
          }
        } catch (_) {
        }

        const textarea = document.createElement("textarea");
        textarea.value = text;
        textarea.style.position = "fixed";
        textarea.style.opacity = "0";
        document.body.appendChild(textarea);
        textarea.focus();
        textarea.select();
        try {
          document.execCommand("copy");
        } finally {
          document.body.removeChild(textarea);
        }
      },
      args: [textToCopy]
    });
  } catch (err) {
    console.warn("Auto-copy warning:", err);
  }
}

chrome.contextMenus.onClicked.addListener(async (info, tab) => {
  if (info.menuItemId === "translate-to-darija" && info.selectionText) {
    const selectedText = info.selectionText.trim();
    if (!selectedText) return;

    await copySelectionToClipboard(tab?.id, selectedText);

    await chrome.storage.local.set({
      pendingText: selectedText,
      timestamp: Date.now()
    });

    if (tab && tab.windowId) {
      await chrome.sidePanel.open({ windowId: tab.windowId });
    }
  }
});