let lastSentText = "";
let debounceTimer = null;

function sendSelectedText() {
  const selection = window.getSelection();
  if (!selection) return;

  const selectedText = selection.toString().trim();

  if (!selectedText || selectedText.length < 2 || selectedText === lastSentText) {
    return;
  }

  lastSentText = selectedText;

  try {
    chrome.storage.local.set({
      pendingText: selectedText,
      source: "mouse-selection",
      timestamp: Date.now()
    });
  } catch (_) {
  }
}

document.addEventListener("mouseup", () => {
  clearTimeout(debounceTimer);

  debounceTimer = setTimeout(sendSelectedText, 150);
});