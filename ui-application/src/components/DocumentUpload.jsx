import { useState } from "react";

export default function DocumentUpload() {
  const [file, setFile] = useState(null);
  const [message, setMessage] = useState("");
  const [uploading, setUploading] = useState(false);

  async function handleUpload(event) {
    event.preventDefault();

    if (!file) {
      setMessage("Please select a PDF file.");
      return;
    }

    const formData = new FormData();
    formData.append("file", file);

    try {
      setUploading(true);
      setMessage("");

      const response = await fetch("/api/v1/documents", {
        method: "POST",
        body: formData,
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || `Upload failed (${response.status})`);
      }

      const result = await response.json();

      setMessage(
        `Uploaded successfully: ${result.fileName} (Version ${result.version})`
      );
      setFile(null);
      event.target.reset();
    } catch (error) {
      setMessage(error.message || "Unable to upload the document.");
    } finally {
      setUploading(false);
    }
  }

  return (
    <section>
      <h2>Upload a document</h2>

      <form onSubmit={handleUpload}>
        <input
          type="file"
          accept=".pdf,application/pdf"
          onChange={(event) => setFile(event.target.files?.[0] ?? null)}
        />

        <button type="submit" disabled={uploading}>
          {uploading ? "Uploading..." : "Upload PDF"}
        </button>
      </form>

      {message && <p role="status">{message}</p>}
    </section>
  );
}