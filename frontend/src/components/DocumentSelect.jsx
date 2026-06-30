import { useEffect, useState } from "react";
import api from "../api/client";

export default function DocumentSelect({ value, onChange }) {
  const [documents, setDocuments] = useState([]);

  useEffect(() => {
    api.get("/documents").then(({ data }) => setDocuments(data.data.content || []));
  }, []);

  return (
    <select className="input" value={value} onChange={(event) => onChange(event.target.value)}>
      <option value="">Select processed study material</option>
      {documents.map((document) => (
        <option key={document.id} value={document.id}>
          {document.fileName} - {document.type || "PDF"} - {document.category || "General"} - {document.status}
        </option>
      ))}
    </select>
  );
}
