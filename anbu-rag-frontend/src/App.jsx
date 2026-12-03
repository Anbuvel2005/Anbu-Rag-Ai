import { useState } from "react";
import "./App.css";

function App() {
  const [message, setMessage] = useState("");
  const [chat, setChat] = useState([]);
  const [loading, setLoading] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [uploadStatus, setUploadStatus] = useState("");

  // CHAT FUNCTION
  const sendMessage = async () => {
    if (!message.trim() || loading) return;

    const question = message;

    setChat((prev) => [...prev, { role: "user", text: question }]);

    setMessage("");
    setLoading(true);

    try {
      const response = await fetch(
        `http://localhost:8081/api/chat?message=${encodeURIComponent(question)}`,
      );

      const answer = await response.text();

      if (!response.ok) {
        throw new Error(answer || "Chat request failed");
      }

      setChat((prev) => [...prev, { role: "ai", text: answer }]);
    } catch (error) {
      console.error("Chat Error:", error);

      setChat((prev) => [
        ...prev,
        {
          role: "ai",
          text: "Unable to connect to the server. Please check your backend.",
        },
      ]);
    } finally {
      setLoading(false);
    }
  };

  // PDF UPLOAD FUNCTION
  const uploadPDF = async (event) => {
    const file = event.target.files[0];

    if (!file) return;

    if (!file.name.toLowerCase().endsWith(".pdf")) {
      setUploadStatus("Please select a PDF file!");
      event.target.value = "";
      return;
    }

    const formData = new FormData();

    formData.append("file", file);

    setUploading(true);
    setUploadStatus("Uploading PDF... Please wait.");

    try {
      const response = await fetch(
        "http://localhost:8081/api/documents/upload",
        {
          method: "POST",
          body: formData,
        },
      );

      const result = await response.text();

      if (!response.ok) {
        throw new Error(result || "PDF upload failed");
      }

      setUploadStatus(result);
    } catch (error) {
      console.error("PDF Upload Error:", error);

      setUploadStatus("Upload failed: " + error.message);
    } finally {
      setUploading(false);
      event.target.value = "";
    }
  };

  // FRONTEND UI
  return (
    <div className="app">
      {/* SIDEBAR */}

      <aside className="sidebar">
        <h2>ANBU AI</h2>

        <p>RAG ASSISTANT</p>

        <label className="upload">
          {uploading ? "Uploading..." : "+ Upload PDF"}

          <input
            type="file"
            accept=".pdf,application/pdf"
            onChange={uploadPDF}
            hidden
            disabled={uploading}
          />
        </label>

        {uploadStatus && <div className="upload-status">{uploadStatus}</div>}

        <div className="sidebar-bottom">
          Powered by Spring Boot
          <br />
          Ollama + PGVector
        </div>
      </aside>

      {/* MAIN CHAT AREA */}

      <main className="main">
        <header>
          <h3>ANBU RAG AI</h3>

          <span>● Local AI Connected</span>
        </header>

        {/* CHAT MESSAGES */}

        <section className="chat-area">
          {chat.length === 0 && (
            <div className="welcome">
              <h1>Welcome to ANBU RAG AI</h1>

              <p>Upload your PDF and ask questions about its content.</p>
            </div>
          )}

          {chat.map((item, index) => (
            <div key={index} className={`message ${item.role}`}>
              <b>{item.role === "user" ? "You" : "ANBU AI"}</b>

              <p>{item.text}</p>
            </div>
          ))}

          {loading && <p className="loading">ANBU AI is thinking...</p>}
        </section>

        {/* MESSAGE INPUT */}

        <div className="input-area">
          <input
            type="text"
            value={message}
            onChange={(e) => setMessage(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === "Enter") {
                sendMessage();
              }
            }}
            placeholder="Ask anything about your documents..."
            disabled={loading}
          />

          <button onClick={sendMessage} disabled={loading || !message.trim()}>
            {loading ? "Thinking..." : "Send"}
          </button>
        </div>
      </main>
    </div>
  );
}

export default App;
