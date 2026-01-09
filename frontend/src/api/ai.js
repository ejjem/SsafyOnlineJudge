import {aiHttp} from "@/api/http.js";

export async function generateAI(text) {
    const res = await aiHttp.post("/ai/generate", { text });
    return res.data.text; // 텍스트만
}
