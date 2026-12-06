const API_URL = "http://localhost:8080/darija-translator/api/translate";
const USERNAME = "darijaUser";
const PASSWORD = "darijaPass123";

const sourceTextEl = document.getElementById("sourceText");
const translateBtn = document.getElementById("translateBtn");
const speakBtn = document.getElementById("speakBtn");
const autoMouseToggle = document.getElementById("autoMouseToggle");
const resultBox = document.getElementById("resultBox");
const statusMsg = document.getElementById("statusMsg");

async function translateText(text) {
  if (!text || !text.trim()) {
    statusMsg.textContent = "Please enter or select some text first.";
    return;
  }

  translateBtn.disabled = true;
  statusMsg.textContent = "Translating via REST API...";
  resultBox.textContent = "...";

  const basicAuth = "Basic " + btoa(`${USERNAME}:${PASSWORD}`);

  try {
    const response = await fetch(API_URL, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "Authorization": basicAuth
      },
      body: JSON.stringify({ text: text.trim() })
    });

    const data = await response.json();

    if (!response.ok) {
      throw new Error(data.error || `HTTP Error ${response.status}`);
    }

    resultBox.textContent = data.translatedText;
    statusMsg.textContent = "Translated successfully!";
  } catch (err) {
    resultBox.textContent = "";
    statusMsg.textContent = "Error: " + err.message;
  } finally {
    translateBtn.disabled = false;
  }
}

async function pasteAndTranslate(text) {
  sourceTextEl.value = text;
  sourceTextEl.focus();
  statusMsg.textContent = "Selected text pasted automatically. Translating...";
  await chrome.storage.local.remove("pendingText");
  await translateText(text);
}

document.addEventListener("DOMContentLoaded", async () => {
  const data = await chrome.storage.local.get(["pendingText"]);
  if (data.pendingText) {
    await pasteAndTranslate(data.pendingText);
  }
});

chrome.storage.onChanged.addListener(async (changes, area) => {
  if (area === "local" && changes.pendingText && changes.pendingText.newValue) {
    if (autoMouseToggle && !autoMouseToggle.checked) {
      return;
    }
    await pasteAndTranslate(changes.pendingText.newValue);
  }
});

translateBtn.addEventListener("click", () => {
  translateText(sourceTextEl.value);
});

speakBtn.addEventListener("click", () => {
  const textToRead = resultBox.textContent.trim();
  if (!textToRead || textToRead === "..." || textToRead === "Translation will appear here...") {
    return;
  }
  window.speechSynthesis.cancel();
  const utterance = new SpeechSynthesisUtterance(textToRead);
  utterance.lang = "ar-MA";
  window.speechSynthesis.speak(utterance);
});