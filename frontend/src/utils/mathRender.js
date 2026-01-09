// src/utils/mathRender.js
import katex from 'katex';

/**
 * HTML 문자열 안의 수식 표현을 KaTeX HTML로 치환
 *  - \\[ ... \\], \[ ... \], \\( ... \\), \( ... \)
 *  - $$ ... $$, $ ... $ 도 처리
 *  - 내부에 섞인 &nbsp; 는 공백으로 치환
 */
export function renderMathInHtml(html = '') {
  if (!html) return '';

  let result = html;

  // 0) display mode: $$ ... $$
  //   - $$ ... $$ 를 먼저 처리해서 나중에 $ ... $ 와 안 섞이게
  result = result.replace(/\$\$([\s\S]+?)\$\$/g, (match, tex) => {
    const cleaned = tex.replace(/&nbsp;/g, ' ');
    return katex.renderToString(cleaned, {
      displayMode: true,
      throwOnError: false,
    });
  });

  // 1) display mode: \\[ ... \\] 형태 먼저 처리
  result = result.replace(/\\\\\[(.+?)\\\\\]/gs, (match, tex) => {
    const cleaned = tex.replace(/&nbsp;/g, ' ');
    return katex.renderToString(cleaned, {
      displayMode: true,
      throwOnError: false,
    });
  });

  // 2) display mode: \[ ... \]
  result = result.replace(/\\\[(.+?)\\\]/gs, (match, tex) => {
    const cleaned = tex.replace(/&nbsp;/g, ' ');
    return katex.renderToString(cleaned, {
      displayMode: true,
      throwOnError: false,
    });
  });

  // 3) inline mode: \\( ... \\)
  result = result.replace(/\\\\\((.+?)\\\\\)/gs, (match, tex) => {
    const cleaned = tex.replace(/&nbsp;/g, ' ');
    return katex.renderToString(cleaned, {
      displayMode: false,
      throwOnError: false,
    });
  });

  // 4) inline mode: \( ... \)
  result = result.replace(/\\\((.+?)\\\)/gs, (match, tex) => {
    const cleaned = tex.replace(/&nbsp;/g, ' ');
    return katex.renderToString(cleaned, {
      displayMode: false,
      throwOnError: false,
    });
  });

  // 5) inline mode: $ ... $
  //   - $$ ... $$는 이미 위에서 치환되었으니 여기선 단일 $ 페어만 남아 있음
  result = result.replace(/\$([^$]+?)\$/g, (match, tex) => {
    const cleaned = tex.replace(/&nbsp;/g, ' ');
    return katex.renderToString(cleaned, {
      displayMode: false,
      throwOnError: false,
    });
  });

  return result;
}