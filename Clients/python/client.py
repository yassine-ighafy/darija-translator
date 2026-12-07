import base64
import json
import threading
import tkinter as tk
from tkinter import messagebox, scrolledtext
import urllib.error
import urllib.request

API_URL = "http://localhost:8080/darija-translator/api/translate"
DEFAULT_USER = "IGH"
DEFAULT_PASS = "123"


def build_auth_header(username: str, password: str) -> str:
    raw = f"{username}:{password}".encode("utf-8")
    return "Basic " + base64.b64encode(raw).decode("ascii")


def verify_credentials(username: str, password: str) -> None:
    """It tests the credentials with a lightweight request; if it returns a 401 status, a login error is displayed."""
    payload = json.dumps({"text": "ping"}, ensure_ascii=False).encode("utf-8")
    req = urllib.request.Request(
        API_URL,
        data=payload,
        method="POST",
        headers={
            "Content-Type": "application/json; charset=UTF-8",
            "Authorization": build_auth_header(username, password),
        },
    )
    try:
        with urllib.request.urlopen(req, timeout=20) as resp:
            resp.read()
    except urllib.error.HTTPError as e:
        if e.code == 401:
            raise RuntimeError("Username ou Password incorrect (401 Unauthorized).") from e
        # Ila rjّe3 code akhor (b7al 400/200/502), ya3ni Basic Auth daz mzyan
        return
    except urllib.error.URLError as e:
        raise RuntimeError(f"Serveur indisponible: {e.reason}") from e


def request_darija_translation(text: str, username: str, password: str) -> str:
    payload = json.dumps({"text": text}, ensure_ascii=False).encode("utf-8")
    req = urllib.request.Request(
        API_URL,
        data=payload,
        method="POST",
        headers={
            "Content-Type": "application/json; charset=UTF-8",
            "Authorization": build_auth_header(username, password),
        },
    )
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            body = resp.read().decode("utf-8")
            data = json.loads(body)
            return data.get("translatedText", "")
    except urllib.error.HTTPError as e:
        err_body = e.read().decode("utf-8", errors="replace")
        if e.code == 401:
            raise RuntimeError("Session expirée ou identifiants invalides (401).") from e
        raise RuntimeError(f"Erreur HTTP {e.code}: {err_body}") from e
    except urllib.error.URLError as e:
        raise RuntimeError(f"Impossible de joindre le serveur: {e.reason}") from e


class DarijaTranslatorApp:
    def __init__(self, root: tk.Tk) -> None:
        self.root = root
        self.root.title("Darija Translator — Python App")
        self.root.geometry("560x470")
        self.root.configure(bg="#f8fafc")

        self.username = ""
        self.password = ""

        self.login_frame = tk.Frame(root, bg="#f8fafc")
        self.translator_frame = tk.Frame(root, bg="#f8fafc")

        self._build_login_page()
        self._build_translator_page()

        self.show_login_page()

    # ---------------- PAGE 1: LOGIN ----------------
    def _build_login_page(self) -> None:
        card = tk.Frame(
            self.login_frame,
            bg="#ffffff",
            highlightbackground="#cbd5e1",
            highlightthickness=1,
            padx=24,
            pady=24,
        )
        card.pack(expand=True, padx=40, pady=40, fill="x")

        tk.Label(
            card,
            text="Connexion",
            font=("Segoe UI", 18, "bold"),
            bg="#ffffff",
            fg="#0f172a",
        ).pack(anchor="w")

        tk.Label(
            card,
            text="Connectez-vous pour accéder au traducteur Darija.",
            font=("Segoe UI", 10),
            bg="#ffffff",
            fg="#64748b",
        ).pack(anchor="w", pady=(2, 16))

        tk.Label(
            card, text="Username", font=("Segoe UI", 10, "bold"), bg="#ffffff", fg="#334155"
        ).pack(anchor="w")
        self.user_entry = tk.Entry(card, font=("Segoe UI", 11))
        self.user_entry.pack(fill="x", pady=(4, 12))
        self.user_entry.insert(0, DEFAULT_USER)

        tk.Label(
            card, text="Password", font=("Segoe UI", 10, "bold"), bg="#ffffff", fg="#334155"
        ).pack(anchor="w")
        self.pass_entry = tk.Entry(card, font=("Segoe UI", 11), show="*")
        self.pass_entry.pack(fill="x", pady=(4, 16))
        self.pass_entry.insert(0, DEFAULT_PASS)

        self.login_btn = tk.Button(
            card,
            text="Se connecter",
            font=("Segoe UI", 11, "bold"),
            bg="#0d9488",
            fg="#ffffff",
            activebackground="#0f766e",
            activeforeground="#ffffff",
            relief="flat",
            pady=9,
            command=self.on_login_click,
        )
        self.login_btn.pack(fill="x")

        self.login_status = tk.Label(
            card, text="", font=("Segoe UI", 9), bg="#ffffff", fg="#64748b"
        )
        self.login_status.pack(anchor="w", pady=(10, 0))

    def show_login_page(self) -> None:
        self.translator_frame.pack_forget()
        self.login_frame.pack(fill="both", expand=True)

    def on_login_click(self) -> None:
        user = self.user_entry.get().strip()
        pwd = self.pass_entry.get()

        if not user or not pwd:
            messagebox.showwarning("Champs requis", "Please enter your username and password.")
            return

        self.login_btn.configure(state="disabled")
        self.login_status.configure(text="Vérification des identifiants...")

        threading.Thread(target=self._login_worker, args=(user, pwd), daemon=True).start()

    def _login_worker(self, user: str, pwd: str) -> None:
        try:
            verify_credentials(user, pwd)
            self.root.after(0, self._on_login_success, user, pwd)
        except Exception as exc:
            self.root.after(0, self._on_login_error, str(exc))

    def _on_login_success(self, user: str, pwd: str) -> None:
        self.username = user
        self.password = pwd
        self.login_btn.configure(state="normal")
        self.login_status.configure(text="")
        self.show_translator_page()

    def _on_login_error(self, msg: str) -> None:
        self.login_btn.configure(state="normal")
        self.login_status.configure(text="")
        messagebox.showerror("Échec de connexion", msg)

    # ---------------- PAGE 2: TRANSLATOR ----------------
    def _build_translator_page(self) -> None:
        top_bar = tk.Frame(self.translator_frame, bg="#f8fafc")
        top_bar.pack(fill="x", padx=18, pady=(14, 6))

        tk.Label(
            top_bar,
            text="Darija Translator",
            font=("Segoe UI", 16, "bold"),
            bg="#f8fafc",
            fg="#0f172a",
        ).pack(side="left")

        tk.Button(
            top_bar,
            text="Déconnexion",
            font=("Segoe UI", 9, "bold"),
            bg="#e2e8f0",
            fg="#0f172a",
            relief="flat",
            padx=10,
            pady=4,
            command=self.on_logout_click,
        ).pack(side="right")

        self.session_label = tk.Label(
            self.translator_frame,
            text="",
            font=("Segoe UI", 9),
            bg="#f8fafc",
            fg="#0d9488",
        )
        self.session_label.pack(anchor="w", padx=18, pady=(0, 8))

        tk.Label(
            self.translator_frame,
            text="Texte source :",
            font=("Segoe UI", 10, "bold"),
            bg="#f8fafc",
            fg="#334155",
        ).pack(anchor="w", padx=18, pady=(0, 4))

        self.input_box = scrolledtext.ScrolledText(
            self.translator_frame, height=4, font=("Segoe UI", 11), wrap=tk.WORD
        )
        self.input_box.pack(fill="x", padx=18)
        self.input_box.insert("1.0", "Where can I find a pharmacy?")

        self.translate_btn = tk.Button(
            self.translator_frame,
            text="Traduire en Darija",
            font=("Segoe UI", 11, "bold"),
            bg="#0d9488",
            fg="#ffffff",
            activebackground="#0f766e",
            activeforeground="#ffffff",
            relief="flat",
            padx=14,
            pady=8,
            command=self.on_translate_click,
        )
        self.translate_btn.pack(anchor="w", padx=18, pady=10)

        self.status_label = tk.Label(
            self.translator_frame,
            text="",
            font=("Segoe UI", 9),
            bg="#f8fafc",
            fg="#64748b",
        )
        self.status_label.pack(anchor="w", padx=18)

        tk.Label(
            self.translator_frame,
            text="Traduction en Darija :",
            font=("Segoe UI", 10, "bold"),
            bg="#f8fafc",
            fg="#334155",
        ).pack(anchor="w", padx=18, pady=(6, 4))

        self.output_box = scrolledtext.ScrolledText(
            self.translator_frame,
            height=5,
            font=("Segoe UI", 12),
            wrap=tk.WORD,
            state="disabled",
            bg="#ffffff",
        )
        self.output_box.pack(fill="both", expand=True, padx=18, pady=(0, 16))

    def show_translator_page(self) -> None:
        self.login_frame.pack_forget()
        self.session_label.configure(text=f"Connecté en tant que : {self.username}")
        self.set_output("")
        self.status_label.configure(text="")
        self.translator_frame.pack(fill="both", expand=True)

    def on_logout_click(self) -> None:
        self.username = ""
        self.password = ""
        self.pass_entry.delete(0, tk.END)
        self.show_login_page()

    def set_output(self, text: str) -> None:
        self.output_box.configure(state="normal")
        self.output_box.delete("1.0", tk.END)
        self.output_box.insert("1.0", text)
        self.output_box.configure(state="disabled")

    def on_translate_click(self) -> None:
        source_text = self.input_box.get("1.0", tk.END).strip()
        if not source_text:
            messagebox.showwarning("Champ vide", "Please enter some text before translating.")
            return

        self.translate_btn.configure(state="disabled")
        self.status_label.configure(text="Traduction en cours...")
        self.set_output("...")

        threading.Thread(
            target=self._translate_worker,
            args=(source_text, self.username, self.password),
            daemon=True,
        ).start()

    def _translate_worker(self, source_text: str, username: str, password: str) -> None:
        try:
            translated = request_darija_translation(source_text, username, password)
            self.root.after(0, self._on_translate_success, translated)
        except Exception as exc:
            self.root.after(0, self._on_translate_error, str(exc))

    def _on_translate_success(self, translated: str) -> None:
        self.set_output(translated)
        self.status_label.configure(text="Traduction réussie.")
        self.translate_btn.configure(state="normal")

    def _on_translate_error(self, message: str) -> None:
        self.set_output("")
        self.status_label.configure(text="Erreur.")
        self.translate_btn.configure(state="normal")
        messagebox.showerror("Erreur API", message)


if __name__ == "__main__":
    root = tk.Tk()
    app = DarijaTranslatorApp(root)
    root.mainloop()
