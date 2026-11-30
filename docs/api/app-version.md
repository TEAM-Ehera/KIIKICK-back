# iOS 앱 버전 확인 API

[전체 API 목록](../api-spec.md)

<a id="app-01"></a>
## APP-01 앱 버전 확인

```http
GET /api/v1/app/version?version=1.9.0
```

iOS 앱이 실행될 때 로그인 전에 호출한다. Authorization 헤더를 생략하고
설치된 앱의 [`CFBundleShortVersionString`](https://developer.apple.com/documentation/bundleresources/information-property-list/cfbundleshortversionstring)을
`version` 쿼리에 넣는다. `1.9.0`처럼 점으로 구분된 세 개의 숫자 구성 요소가 필요하다.

### 200 응답

```json
{
  "latestVersion": "1.10.2",
  "forceUpdateRequired": true
}
```

| 필드 | 의미 |
| --- | --- |
| `latestVersion` | 서버에 설정된 최신 iOS 출시 버전. 미설정이면 `null` |
| `forceUpdateRequired` | 설치 버전이 설정된 최신 출시 버전보다 낮을 때 `true`. 같거나 더 높거나 설정이 비어 있으면 `false` |

서버는 주·부·패치 버전을 숫자로 비교한다. 예를 들어 `1.9.0 < 1.10.2`다.
앱은 `forceUpdateRequired`가 `true`일 때 강제 업데이트 화면과 App Store 이동을 처리한다.
응답은 `Cache-Control: no-store`를 포함한다.

### 400 응답

`version`을 생략하거나 형식이 잘못되면 `400 Bad Request`와 아래 본문을 반환한다.

```json
{"message":"version은 점으로 구분된 세 개의 숫자(예: 1.0.0)로 입력해주세요."}
```

### 최신 버전 설정

서버 환경변수 `KIIKICK_IOS_LATEST_VERSION`에 App Store에서 사용자가 설치할 수 있게 된 버전을 설정한다.
설정 변경은 서버 프로세스를 다시 시작하거나 컨테이너를 다시 만들 때 적용된다.
비워 두면 강제 업데이트를 비활성화한다. 형식이 잘못된 값이 설정되면 서버는 시작에 실패한다.
Docker 배포 절차는 [배포 문서](../../ops/deploy/README.md#ios-앱-버전-설정)를 따른다.
