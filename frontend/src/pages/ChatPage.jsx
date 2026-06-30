import { useState } from "react";
import api from "../api/client";
import DocumentSelect from "../components/DocumentSelect.jsx";

export default function ChatPage() {
  const [documentId, setDocumentId] = useState("");
  const [question, setQuestion] = useState("");
  const [messages, setMessages] = useState([]);

  const ask = async () => {
    const { data } = await api.post("/chat", { documentId: Number(documentId), question });
    setMessages([...messages, { role: "user", text: question }, { role: "ai", text: data.data.answer, citations: data.data.citations }]);
    setQuestion("");
  };

  return (
    <section className="space-y-5">
      <h1 className="text-2xl font-bold">Chat With Documents</h1>
      <div className="panel rounded-md p-4"><DocumentSelect value={documentId} onChange={setDocumentId} /></div>
      <div className="panel min-h-96 rounded-md p-4">
        {messages.map((message, index) => <div key={index} className={`mb-3 max-w-3xl rounded-md p-3 ${message.role === "user" ? "ml-auto bg-mint text-white" : "bg-black/5 dark:bg-white/10"}`}><p className="whitespace-pre-wrap text-sm">{message.text}</p>{message.citations && <p className="mt-2 text-xs opacity-70">{message.citations.join(", ")}</p>}</div>)}
      </div>
      <div className="flex gap-3"><input className="input" value={question} onChange={(e) => setQuestion(e.target.value)} placeholder="Ask a question grounded in the selected material" /><button className="btn-primary" disabled={!documentId || !question} onClick={ask}>Ask</button></div>
    </section>
  );
}
