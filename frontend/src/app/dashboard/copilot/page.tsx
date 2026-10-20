// frontend/src/app/dashboard/copilot/page.tsx
"use client";

import { useState } from "react";
import { apiClient } from "@/lib/apiClient";
import { useAuth } from "@/context/AuthContext";

interface CopilotResponse {
  triggerKeyword: string;
  responseMessage: string;
  publicReplyVariations: string[];
}

export default function CopilotPage() {
  const { workspaceId } = useAuth();
  const [prompt, setPrompt] = useState("");
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState("");
  const [generatedWorkflow, setGeneratedWorkflow] = useState<CopilotResponse | null>(null);

  const handleGenerate = async () => {
    if (!prompt.trim()) return;
    setIsLoading(true);
    setError("");
    setGeneratedWorkflow(null);

    try {
      const data = await apiClient("/copilot/generate", {
        method: "POST",
        body: JSON.stringify({ prompt }),
      });
      setGeneratedWorkflow(data);
    } catch (err: any) {
      setError(err.message || "Failed to generate workflow. Make sure your API key is set.");
    } finally {
      setIsLoading(false);
    }
  };

  const handleSave = async () => {
    // In a future step, this will POST to /api/workflows
    alert("Workflow saved! (This will be wired to your database next)");
  };

  return (
    <div className="max-w-4xl space-y-6">
      <header>
        <h1 className="text-3xl font-bold tracking-tight text-gray-900">AI Campaign Copilot</h1>
        <p className="mt-2 text-sm text-gray-500">
          Describe your automation goal, and Gemini will build the workflow for you.
        </p>
      </header>

      {/* Prompt Input Section */}
      <div className="rounded-lg bg-white p-6 shadow sm:p-8">
        <label htmlFor="prompt" className="block text-sm font-medium text-gray-700">
          What do you want to automate?
        </label>
        <div className="mt-2">
          <textarea
            id="prompt"
            rows={4}
            className="block w-full rounded-md border-gray-300 shadow-sm focus:border-blue-500 focus:ring-blue-500 sm:text-sm border p-3"
            placeholder="e.g., When someone comments 'LAUNCH', reply with a high-five and send them my Notion template link in a DM."
            value={prompt}
            onChange={(e) => setPrompt(e.target.value)}
          />
        </div>
        <div className="mt-4 flex justify-end">
          <button
            onClick={handleGenerate}
            disabled={isLoading || !prompt.trim()}
            className="inline-flex items-center rounded-md border border-transparent bg-blue-600 px-4 py-2 text-sm font-medium text-white shadow-sm hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2 disabled:bg-blue-400"
          >
            {isLoading ? "Generating with Gemini..." : "Generate Workflow"}
          </button>
        </div>
        {error && <p className="mt-4 text-sm text-red-600">{error}</p>}
      </div>

      {/* Results Preview Section */}
      {generatedWorkflow && (
        <div className="rounded-lg border border-green-200 bg-green-50 p-6 shadow sm:p-8">
          <h2 className="text-lg font-medium text-green-900">Review Your Campaign</h2>
          
          <div className="mt-6 space-y-6">
            <div>
              <label className="block text-sm font-medium text-gray-700">Trigger Keyword</label>
              <input
                type="text"
                value={generatedWorkflow.triggerKeyword}
                onChange={(e) => setGeneratedWorkflow({...generatedWorkflow, triggerKeyword: e.target.value})}
                className="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-green-500 focus:ring-green-500 sm:text-sm border p-2"
              />
              <p className="mt-1 text-xs text-gray-500">Followers must comment this exact word.</p>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700">Private DM (Response Message)</label>
              <textarea
                rows={3}
                value={generatedWorkflow.responseMessage}
                onChange={(e) => setGeneratedWorkflow({...generatedWorkflow, responseMessage: e.target.value})}
                className="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-green-500 focus:ring-green-500 sm:text-sm border p-2"
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700">Public Comment Replies (Anti-Spam Variations)</label>
              <ul className="mt-2 space-y-2">
                {generatedWorkflow.publicReplyVariations.map((reply, idx) => (
                  <li key={idx} className="rounded-md bg-white p-2 text-sm text-gray-700 border border-gray-200">
                    {reply}
                  </li>
                ))}
              </ul>
            </div>
          </div>

          <div className="mt-6 flex justify-end space-x-3">
            <button
              onClick={() => setGeneratedWorkflow(null)}
              className="rounded-md border border-gray-300 bg-white px-4 py-2 text-sm font-medium text-gray-700 shadow-sm hover:bg-gray-50"
            >
              Discard
            </button>
            <button
              onClick={handleSave}
              className="inline-flex justify-center rounded-md border border-transparent bg-green-600 px-4 py-2 text-sm font-medium text-white shadow-sm hover:bg-green-700"
            >
              Save & Activate
            </button>
          </div>
        </div>
      )}
    </div>
  );
}