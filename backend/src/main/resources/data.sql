-- =========================
-- users (중복 삽입 방지: email 기준)
-- =========================

-- admin@soj.com
INSERT INTO users (email, password, name, user_role)
SELECT 'admin@soj.com',
       '$2a$10$Q/aMruyuEEXc12Lug/.HMuvEIDpMJacOWjk1JD13rKN8lYgICjqH2',
       '관리자',
       'ADMIN'
    WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'admin@soj.com'
);

-- user1@soj.com
INSERT INTO users (email, password, name, user_role)
SELECT 'user1@soj.com',
       '$2a$10$LpXRK9tKbyD7D5jnXiLrM.xSaHv3h5mPH95ZSNm.vYsS6mCWSlvKu',
       '김코딩',
       'USER'
    WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'user1@soj.com'
);

-- user2@soj.com
INSERT INTO users (email, password, name, user_role)
SELECT 'user2@soj.com',
       '$2a$10$LpXRK9tKbyD7D5jnXiLrM.xSaHv3h5mPH95ZSNm.vYsS6mCWSlvKu',
       '이테스트',
       'USER'
    WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'user2@soj.com'
);

-- =========================
-- notices (중복 삽입 방지: type+title 기준)
-- author_id는 admin(id=1)을 전제로 하지 않고,
-- admin@soj.com의 실제 id를 조회해서 넣도록 구성
-- =========================

-- NOTICE: 주의사항
INSERT INTO notices (type, title, content, author_id)
SELECT
    'NOTICE',
    '주의사항',
    '⚠️ 주의사항\n\n- AI 기능 안내\nAI는 외부 API를 사용하기 때문에 응답까지 다소 시간이 걸릴 수 있어요.\n요청 중 새로고침을 하면 로딩이 처음부터 다시 시작되니, 잠시만 기다려주세요.\n\n- 컴파일 관련 안내\n컴파일 결과에 따라 한글 출력이 정상적으로 표시되지 않을 수 있어요.\n\n- 코딩테스트 생성 시 주의사항\n코딩테스트 생성 후 제공되는 입장 코드는 반드시 따로 저장해두세요.\n문제 목록을 불러오고 시험을 구성하는 과정에서 약간의 시간이 걸릴 수 있어요.\n잠시 기다리면 정상적으로 생성이 완료돼요.',
    (SELECT id FROM users WHERE email='admin@soj.com' LIMIT 1)
WHERE NOT EXISTS (
    SELECT 1 FROM notices WHERE type='NOTICE' AND title='주의사항'
    );

-- HELP: SOJ 사용법
INSERT INTO notices (type, title, content, author_id)
SELECT
    'HELP',
    'SOJ 사용법',
    '🧩 문제 생성 방법 (CodeNote)\n\n문제 번호를 입력하면 백준 문제 정보를 자동으로 불러와요.\n문제 설명, 예제, 제한 조건이 자동으로 세팅돼서 바로 풀이를 시작할 수 있어요.\n한 번 생성한 문제는 CodeNote에서 계속 관리할 수 있어요.\n\n────────────────────────\n\n📝 CodeNote 사용법\n\n문제 확인\n왼쪽에서 문제 설명, 입력·출력 조건, 예제를 확인할 수 있어요.\n\n코드 작성 & 실행\n오른쪽 CODE 탭에서 코드를 작성하고 Run 버튼으로 바로 실행해볼 수 있어요.\n\n메모 정리\nMEMO 탭에서는 풀이 아이디어, 실수한 부분, 핵심 포인트를 자유롭게 정리할 수 있어요.\n\nAI 도움 받기\nAI CHAT 탭에서 해설, 힌트, 디버깅, 코드 개선 등을 버튼 하나로 요청할 수 있어요.\n\n풀이 상태 관리\n하단에서 풀이중 / 풀이 완료 상태를 토글하고 Save로 코드와 메모를 저장하세요.\n\n────────────────────────\n\n📝 코딩테스트 생성 방법\n\n테스트 제목, 시험 시간, 문제 목록을 설정해 코딩테스트를 만들 수 있어요.\n여러 문제를 한 번에 묶어서 실전 시험 환경처럼 구성할 수 있어요.\n생성된 코딩테스트는 입장 코드(Access Code)로 관리돼요.\n\n────────────────────────\n\n🚪 코딩테스트 입장 방법\n\n코딩테스트에서 제공된 입장 코드를 입력하면 바로 시험에 들어갈 수 있어요.\n입장 시 시험 시작 시간과 종료 시간이 자동으로 적용돼요.\n시험이 이미 종료된 경우에는 타이머만 표시되고 시험은 진행되지 않아요.\n\n────────────────────────\n\n⏱️ CodingTest 사용법\n\n시험 정보 확인\n상단에서 시험 제목과 남은 시간을 확인할 수 있어요.\n\n문제 전환\n오른쪽 상단의 숫자 버튼을 눌러 문제를 자유롭게 이동할 수 있어요.\n\n문제별 코드 작성\n각 문제마다 코드가 자동으로 분리 저장돼서 안심하고 작성할 수 있어요.\n\n코드 실행\nRun 버튼으로 현재 문제의 코드를 바로 실행해볼 수 있어요.\n\n제출 준비\nSubmit을 누르면 문제별 코드 확인 및 복사·제출이 가능해요.\n\n시간 종료 안내\n시험 시간이 끝나면 자동으로 안내가 표시돼요.',
    (SELECT id FROM users WHERE email='admin@soj.com' LIMIT 1)
WHERE NOT EXISTS (
    SELECT 1 FROM notices WHERE type='HELP' AND title='SOJ 사용법'
    );
