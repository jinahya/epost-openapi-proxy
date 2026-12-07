# epost-openapi-proxy

[![Java CI with Maven](https://github.com/jinahya/epost-openapi-proxy/actions/workflows/maven.yml/badge.svg)](https://github.com/jinahya/epost-openapi-proxy/actions/workflows/maven.yml)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=jinahya_epost-openapi-proxy&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=jinahya_epost-openapi-proxy)
[![Maven Central Version](https://img.shields.io/maven-central/v/io.github.jinahya/epost-openapi-proxy)](https://central.sonatype.com/artifact/io.github.jinahya/epost-openapi-proxy/overview)

## Abstract

An application for
proxying [과학기술정보통신부 우정사업본부 APIs](https://www.data.go.kr/tcs/dss/selectDataSetList.do?dType=API&keyword=%EA%B3%BC%ED%95%99%EA%B8%B0%EC%88%A0%EC%A0%95%EB%B3%B4%ED%86%B5%EC%8B%A0%EB%B6%80+%EC%9A%B0%EC%A0%95%EC%82%AC%EC%97%85%EB%B3%B8%EB%B6%80&operator=AND&detailKeyword=&publicDataPk=&recmSe=N&detailText=&relatedKeyword=&commaNotInData=&commaAndData=&commaOrData=&must_not=&tabId=&dataSetCoreTf=&coreDataNm=&sort=&relRadio=&orgFullName=&orgFilter=&org=&orgSearch=&currentPage=1&perPage=10&brm=&instt=&svcType=&kwrdArray=&extsn=&coreDataNmArray=&pblonsipScopeCode=)
using [Spring Cloud Gateway](https://spring.io/projects/spring-cloud-gateway).

기본적으로 [공공데이터포털] 에서 발급받은 `인증키`(`serviceKey`) 를 이용하여 `openapi.epost.go.kr` 를 호출하는 방법은 아래와 같다.

```mermaid
%%{init: {
  'sequence': {
    'messageAlign': 'left'
   },
  'fontFamily': 'monospace'
}}%%
sequenceDiagram
    CLIENT ->> EPOST: GET /postal/...?serviceKey=...<br>HOST: <EPOST>
    EPOST -->> CLIENT: 200 OK
```

본 모듈은 아래와 같은 기능을 포함하고 있다.

* 설정된 `인증키`(`?serviceKey`)를 추가
* 응답 캐싱

```mermaid
%%{init: {
  'sequence': {
    'messageAlign': 'left'
   },
  'fontFamily': 'monospace'
}}%%
sequenceDiagram
    CLIENT ->> PROXY(R): GET /postal/...<br>HOST: <PROXY(R)>
    PROXY(R) ->> EPOST: (-> AddRequestParameter)<br><br>GET /postal/...?&serviceKey=...<br>Host: <EPOST>
    EPOST -->> PROXY(R): 200 OK
    PROXY(R) -->> CLIENT: 200 OK<br><br>(LocalResponseCache <-)
```

추가로, 좀더 **세련된(?)**, API 가 정의되었다.

```mermaid
%%{init: {
  'sequence': {
    'messageAlign': 'left'
   },
  'fontFamily': 'monospace'
}}%%
sequenceDiagram
    CLIENT ->> PROXY(A): GET /api/...<br>HOST: <PROXY>
    PROXY(A) ->> PROXY(R): GET /postal/...<br>Host: localhost
    PROXY(R) ->> EPOST: GET /postal/...?serviceKey=...<br>Host: <EPOST>
    EPOST -->> PROXY(R): 200 OK
    PROXY(R) -->> PROXY(A): 200 OK
    PROXY(A) -->> CLIENT: 200 OK
```

## Services

아래에 열거된(개발된) 모든 서비스들에 대해 데이터 활용 신청을 해야 한다. (동일한 `인증키`에 `활용`이 추가되는 구조인 듯 하다.)

| api             | service              | route.id                                         | notes |
|-----------------|----------------------|--------------------------------------------------|-------|
| [우편번호 다운로드 서비스] | 우편번호 DB 다운로드 서비스     | `download_area_code_service`                     |       |      
| [영문우편번호조회서비스]   | 영문 우편번호 조회 서비스       | `retrieve_eng_address_service`                   |       |      
| [지번주소조회 서비스]    | 지번주소 5자리 우편번호 조회 서비스 | `retrieve_lot_number_adress_area_cd_service`     | `brtcCd`/`signguCd`/`emdCd` 는 한글명 (예: `서울`/`종로구`/`가회동`) |      
| [우편번호 정보조회]     | 통합검색 5자리 우편번호 조회서비스  | `retrieve_new_adress_area_cd_search_all_service` |       |      
| [도로명주소조회서비스]    | 새주소 5자리 우편번호 조회서비스   | `retrieve_new_adress_area_cd_service`            |       |
| [국내우편물 종적 조회 서비스] | 국내우편물 배송조회 서비스 | `retrieve_longitudinal_service`                  | 등기번호(`rgist`)로 조회 |

### Configuration

* 모든 route 는 `epost-openapi-proxy-routes.yaml` 에 정의되어 있고, `application-epost-openapi-proxy-development.yaml` 과
  `application-epost-openapi-proxy-production.yaml` 이 이를 import 한다.
* wire logging (`wiretap`) 은 development 에서만 켜진다. 테스트용 logback 설정은 로그에서 `serviceKey` 값을 `****` 로 가린다.
* `openapi.epost.go.kr` 는 HTTP 만 지원한다 (HTTPS 불가).

## How to build

### JDK / JRE

최신의 LTS(`25`) 가 필요하다. (Spring Boot 4.2, Spring Cloud 2026.0)

### How to test

```commandline
$ ./mvnw clean test
```

### How to verify

발급받은 `인증키` 를 `SERVICE_KEY` 라는 이름의 환경 변수에 저장한다.

```commandline
$ SERVICE_KEY=<your-own-URL-DECODED-service-key> ./mvnw -Pfailsafe clean verify
```

e.g.

```commandline
$ SERVICE_KEY='...==' ./mvnw -Pfailsafe clean verify
```

---

## How to run

본 모듈은 `@SpringBootApplication` 으로 annotate 된 class 를 (`main`이 아닌) `test` 모듈에 포함하고 있다.

아래와 같이 실행한 후 [Swagger UI](http://localhost:8080/swagger-ui.html) 를 열어서 확인한다.

```commandline
$ SERVICE_KEY='...==' ./mvnw spring-boot:test-run
```

---

## How to use / extend

See [epost-openapi-proxy-sample-application](https://github.com/onacit/epost-openapi-proxy-sample-application).

---

## Links

### www.epost.go.kr

* [우편번호 DB와 검색기 소개](https://www.epost.go.kr/search/zipcode/cmzcd002k01.jsp)
    * [우편번호 DB파일](https://www.epost.go.kr/search/zipcode/areacdAddressDown.jsp)

### github.com

* [spring-cloud/spring-cloud-gateway](https://github.com/spring-cloud/spring-cloud-gateway)
    * [Double encoded URLs](https://github.com/spring-cloud/spring-cloud-gateway/issues/2065) (issues/2065)
    * [Route Configuration Not Merging from Imported YAML Files](https://github.com/spring-cloud/spring-cloud-gateway/issues/3098)
    * [#3466 AddRequestParameter double encodes parameter value](https://github.com/spring-cloud/spring-cloud-gateway/issues/3466) (still open, but no longer reproducible with Gateway 5.x; `_AddRequestParameterIfNotPresent` remains, as there's no stock _if-not-present_ variant for parameters)
    * ~~[#3474 Forwarding route produces error at the first request](https://github.com/spring-cloud/spring-cloud-gateway/issues/3474)~~ (no `forward:` routes any more)
    * [Actuator endpoint with Springdoc circular references #3111](https://github.com/spring-cloud/spring-cloud-gateway/issues/3111)
* [springdoc/springdoc-openapi](https://github.com/springdoc/springdoc-openapi)
    * ~~[An unresolvable circular reference with management.endpoint.gateway.enabled=true #2814](https://github.com/springdoc/springdoc-openapi/issues/2814)~~ (`management.endpoint.gateway.enabled` is replaced by `.access`)

### https://mimetype.io

* [All MIME types](https://mimetype.io/all-types)

### https://www.iana.org

* [/assignments/media-types/application/zip](https://www.iana.org/assignments/media-types/application/zip)

### stackoverflow.com

* [How to encode the filename parameter of Content-Disposition header in HTTP?](https://stackoverflow.com/q/93551/330457)
* [HATEOAS: absolute or relative URLs?](https://stackoverflow.com/q/2239405/330457)
* ~~[Spring Boot Unit Test ignores logging.level](https://stackoverflow.com/a/41639534/330457)~~ (no `logging.level` used; see `logback-test.xml`)

### [developers.mozilla.org](https://developer.mozilla.org) ([en_US](https://developer.mozilla.org/en_US/))

* [/docs/Web/HTTP/Headers/Content-Disposition](https://developer.mozilla.org/docs/Web/HTTP/Headers/Content-Disposition) ([en_US](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Content-Disposition))

---

[공공데이터포털]: https://www.data.go.kr/

[우편번호 다운로드 서비스]: https://www.data.go.kr/data/15000302/openapi.do

[영문우편번호조회서비스]: https://www.data.go.kr/data/15059038/openapi.do

[지번주소조회 서비스]: https://www.data.go.kr/data/15000268/openapi.do

[우편번호 정보조회]: https://www.data.go.kr/data/15056971/openapi.do

[도로명주소조회서비스]: https://www.data.go.kr/data/15000124/openapi.do

[국내우편물 종적 조회 서비스]: https://www.data.go.kr/data/15000390/openapi.do
