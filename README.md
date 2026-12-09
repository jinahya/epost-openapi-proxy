# epost-openapi-proxy

[![Java CI with Maven](https://github.com/jinahya/epost-openapi-proxy/actions/workflows/maven.yml/badge.svg)](https://github.com/jinahya/epost-openapi-proxy/actions/workflows/maven.yml)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=jinahya_epost-openapi-proxy&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=jinahya_epost-openapi-proxy)
[![Maven Central Version](https://img.shields.io/maven-central/v/io.github.jinahya/epost-openapi-proxy)](https://central.sonatype.com/artifact/io.github.jinahya/epost-openapi-proxy/overview)

## Abstract

An application module for a proxy application of [과학기술정보통신부 우정사업본부 APIs](https://www.data.go.kr/tcs/dss/selectDataSetList.do?dType=API&keyword=%EA%B3%BC%ED%95%99%EA%B8%B0%EC%88%A0%EC%A0%95%EB%B3%B4%ED%86%B5%EC%8B%A0%EB%B6%80+%EC%9A%B0%EC%A0%95%EC%82%AC%EC%97%85%EB%B3%B8%EB%B6%80&operator=AND&detailKeyword=&publicDataPk=&recmSe=N&detailText=&relatedKeyword=&commaNotInData=&commaAndData=&commaOrData=&must_not=&tabId=&dataSetCoreTf=&coreDataNm=&sort=&relRadio=&orgFullName=&orgFilter=&org=&orgSearch=&currentPage=1&perPage=10&brm=&instt=&svcType=&kwrdArray=&extsn=&coreDataNmArray=&pblonsipScopeCode=)
using [Spring Cloud Gateway](https://spring.io/projects/spring-cloud-gateway).

본 모듈은 **application module** 이다. 애플리케이션의 모든 기능(route 정의, API controller/service, 설정)을 제공하지만,
application class(`@SpringBootApplication`)와 application properties 는 포함하지 않는다. downstream 애플리케이션이 이 둘을
제공하여 본 모듈을 감싸는(wrap) 전용 proxy 애플리케이션을 구성한다. (다른 애플리케이션에 끼워 넣어(embed) 사용하는 용도가 아니다.)
(아래 [Usage](#usage) 참고)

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

## Usage

### Dependency

```xml
<dependency>
  <groupId>io.github.jinahya</groupId>
  <artifactId>epost-openapi-proxy</artifactId>
  <version>${version.epost-openapi-proxy}</version>
</dependency>
```

Spring Boot 4.2 / Spring Cloud 2026.0 (Gateway Server WebFlux) 기반이며, 이들 의존성은 `compile` scope 로 전이된다.

### Component scan

본 모듈은 auto-configuration 을 제공하지 않는다. 애플리케이션에서 `com.github.jinahya.epost.openapi.proxy` 패키지를 scan
해야 하며, 패키지 마커로 `NoOp` class 를 사용할 수 있다.

```java
@ComponentScan(basePackageClasses = {
        Application.class,
        com.github.jinahya.epost.openapi.proxy.NoOp.class
})
@SpringBootApplication
public class Application {

    public static void main(final String... args) {
        SpringApplication.run(Application.class, args);
    }
}
```

### Configuration

route 정의는 jar 에 포함된 설정 파일을 import 하여 사용한다. 그 외 application properties (profile, wire logging 등)는
애플리케이션이 직접 정의한다.

| resource                          | description                                 |
|-----------------------------------|---------------------------------------------|
| `epost-openapi-proxy-routes.yaml` | 모든 route 와 공통 `default-filters` (profile 무관) |

애플리케이션의 설정에서 위 파일을 import 하고, `인증키`를 `epost.openapi.proxy.service-key` 로 지정한다.

| property                                | description                                   | default                      |
|-----------------------------------------|-----------------------------------------------|------------------------------|
| `epost.openapi.proxy.service-key`       | [공공데이터포털] 에서 발급받은 `인증키` (URL-decoded); 필수 |                              |
| `epost.openapi.proxy.upstream.base-uri` | upstream 의 base URI (HTTP 만 지원)               | `http://openapi.epost.go.kr` |

```yaml
spring:
  config:
    import: classpath:epost-openapi-proxy-routes.yaml

epost:
  openapi:
    proxy:
      service-key: ${SERVICE_KEY} # URL-decoded
```

* 모든 route 에 `serviceKey` 파라미터가 (없는 경우에만) 추가된다. (`_AddRequestParameterIfNotPresent`)
* `/postal/...` route 의 응답 캐싱을 원하면 `caffeine` 을 추가하고
  `spring.cloud.gateway.server.webflux.filter.local-response-cache.enabled=true` 로 설정한다. (본 모듈에서 `caffeine` 은
  `test` scope 이므로 전이되지 않는다.) `/api/...` 의 캐싱은 아래 [Caching](#caching) 참고.
* `/api/...` endpoint 들은 내부적으로 자기 자신(`http://127.0.0.1:<port>/postal/...`)의 route 를 호출한다.
* `openapi.epost.go.kr` 는 HTTP 만 지원한다 (HTTPS 불가).
* wire logging 은 request line 의 `serviceKey` 를 그대로 노출하므로, development 에서만 켜고 로그 패턴에서 가리도록 한다.
  (참고: [`src/test/resources/logback-test.xml`](src/test/resources/logback-test.xml))
* actuator 의 gateway endpoint 를 노출할 경우 반드시 `management.endpoint.gateway.access=read-only` 로 설정한다.
  (`unrestricted` 이면 `POST /actuator/gateway/routes` 로 `인증키`를 유출하는 route 를 추가할 수 있다.)

### Response formats

`/api/...` endpoint 들은 (HAL 이 아닌) plain JSON 을 응답한다. (`_links` 없음; 각 endpoint 는 springdoc 의
`/v3/api-docs` 에 문서화되어 있다.)

| `Accept`               | 여러 항목을 응답하는 endpoint      | 단일 항목을 응답하는 endpoint |
|------------------------|----------------------------|----------------------|
| (없음), `*/*`            | `application/json` (JSON 배열) | `application/json`   |
| `application/json`     | JSON 배열                    | JSON 객체              |
| `application/x-ndjson` | 한 줄에 한 항목 (streaming)       | (`406`)              |

* 에러는 `application/problem+json` 으로 응답한다. (`spring.webflux.problemdetails.enabled=true` 인 경우)
* `0.9.0` 부터 HAL (`application/hal+json`, `_links`) 과 `spring-hateoas` 의존성이 제거되었다. 이전 버전에서
  `@EnableHypermediaSupport` 를 사용했다면 제거하고 (필요한 경우 `spring-hateoas` 를 직접 추가한다), `_links` 대신
  문서화된 URI 를 사용한다. `Accept` 없이 목록을 요청하면 NDJSON 대신 JSON 배열을 응답한다.

### Caching

`/api/...` endpoint 들의 upstream 응답 캐싱은 opt-in 이며, 모두 Spring 의 표준 방식으로 제어한다.

* 켜기: 애플리케이션 class 에 `@EnableCaching` 을 추가한다.
* provider 와 설정: 애플리케이션이 provider (Caffeine, Redis 등) 의존성을 추가하고 `spring.cache.*` 로 설정한다.
  provider 없이 `@EnableCaching` 만 추가하면 Spring Boot 는 크기/만료 제한이 없는 `simple`(in-memory map) 을 사용하므로
  반드시 provider 를 지정한다.
* 끄기: `spring.cache.type=none` (또는 `@EnableCaching` 제거)
* `/api` service 들은 `Mono` 를 반환하므로, provider 가 reactive (`Cache#retrieve`) 를 지원해야 한다. Caffeine 은
  `spring.cache.caffeine.cache-mode=async` 가 필요하고, Redis 는 그대로 지원된다.
* cache 이름은 service 별로 하나로 고정되어 있으며, 상수 클래스
  [`ApiCacheNames`](src/main/java/com/github/jinahya/epost/openapi/proxy/web/bind/ApiCacheNames.java) 에 정의되어 있다.
  애플리케이션은 문자열 대신 이 상수들을 참조한다.

  | 상수                                               | 값                                                                  |
  |--------------------------------------------------|--------------------------------------------------------------------|
  | `CACHE_MANAGER`                                  | `cacheManager` (`/api` service 들이 사용하는 `CacheManager` bean 이름)       |
  | `PREFIX`                                         | `epost-openapi-proxy.` (모든 cache 이름의 공통 prefix)                      |
  | `DOWNLOAD_AREA_CODE_SERVICE`                     | `epost-openapi-proxy.download_area_code_service`                     |
  | `RETRIEVE_ENG_ADDRESS_SERVICE`                   | `epost-openapi-proxy.retrieve_eng_address_service`                   |
  | `RETRIEVE_NEW_ADRESS_AREA_CD_SEARCH_ALL_SERVICE` | `epost-openapi-proxy.retrieve_new_adress_area_cd_search_all_service` |
  | `RETRIEVE_NEW_ADRESS_AREA_CD_SERVICE`            | `epost-openapi-proxy.retrieve_new_adress_area_cd_service`            |
* `spring.cache.cache-names` 를 지정하면 `CacheManager` 는 나열된 cache 만 제공하므로, 지정할 경우 위 이름을 **모두** 나열한다.
  (일부만 나열하면 나머지 service 호출 시 `Cannot find cache named ...` 로 실패한다.) 지정하지 않으면 사용 시 생성된다.
* `spring.cache.*` 의 크기/만료 설정(`caffeine.spec`, `redis.time-to-live` 등)은 모든 cache 에 동일하게 적용된다.
  cache 별로 다르게 하려면 애플리케이션이 표준 customizer 로 설정한다.
* key 는 request 객체이며 (`serviceKey` 는 포함되지 않는다), 실패한 응답은 캐싱되지 않는다.
* `/api` service 들은 이름이 `cacheManager`(Spring Boot 의 기본 이름, `ApiCacheNames.CACHE_MANAGER`)인 `CacheManager` 를
  사용한다. 애플리케이션이 직접 `CacheManager` 를 정의하는 경우 이 이름을 사용한다.
* `CacheManager` 가 둘 이상인 경우(예: gateway 의 `local-response-cache` 를 함께 켜면 `gatewayCacheManager` 가 추가된다),
  Spring 은 `@EnableCaching` 시 기본 `CacheManager` 를 요구하므로, 애플리케이션이 `CachingConfigurer` 로 지정해야 한다.
  (예시: [`com.mycompany.Application`](src/test/java/com/mycompany/Application.java))

```java
@Bean
CachingConfigurer cachingConfigurer(
        @Qualifier(ApiCacheNames.CACHE_MANAGER) final ObjectProvider<CacheManager> cacheManager) {
    return new CachingConfigurer() {
        @Override
        public CacheManager cacheManager() {
            return cacheManager.getObject();
        }
    };
}
```

```yaml
spring:
  cache:
    type: caffeine
    caffeine:
      cache-mode: async
      spec: maximumSize=10000,expireAfterWrite=1h
```

cache 별 설정 예시 (Caffeine; async mode 이므로 `buildAsync()`)

```java
@Bean
CacheManagerCustomizer<CaffeineCacheManager> epostOpenapiProxyCaches() {
    return m -> m.registerCustomCache(
            ApiCacheNames.DOWNLOAD_AREA_CODE_SERVICE,
            Caffeine.newBuilder().maximumSize(100).expireAfterWrite(Duration.ofHours(24)).buildAsync()
    );
}
```

cache 별 설정 예시 (Redis)

```java
@Bean
RedisCacheManagerBuilderCustomizer epostOpenapiProxyCaches() {
    return b -> b.withCacheConfiguration(
            ApiCacheNames.DOWNLOAD_AREA_CODE_SERVICE,
            RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofHours(24))
    );
}
```

전체 설정 예시는 [`src/test/resources/application.yaml`](src/test/resources/application.yaml) 를 참고한다.

개발 환경에서만 wire logging 을 켜는 예시 (`application-development.yaml`; `development` profile 에서 자동으로 읽힌다)

```yaml
spring:
  cloud:
    gateway:
      server:
        webflux:
          httpclient:
            wiretap: true # 요청 라인에 service key 가 포함되므로, 로그 패턴에서 마스킹한다
          httpserver:
            wiretap: true
```

운영 환경에서는 켜지 않는다. (기본값은 `false`)

wire log 는 `reactor.netty` 의 `DEBUG` 로 출력된다. `serviceKey` 를 가리는 `logback-spring.xml` 예시

```xml
<configuration>
  <include resource="org/springframework/boot/logging/logback/defaults.xml"/>
  <!-- the service key is masked in messages -->
  <property name="CONSOLE_LOG_PATTERN"
            value="%d{HH:mm:ss.SSS} %5p [%t] %logger{36} : %replace(%msg){'(?i)(servicekey=|servicekey, _genkey_1=)[^&amp;\s&quot;]+', '$1****'}%n%wEx"/>
  <include resource="org/springframework/boot/logging/logback/console-appender.xml"/>
  <root level="info">
    <appender-ref ref="CONSOLE"/>
  </root>
  <springProfile name="development">
    <logger name="org.springframework.cloud.gateway" level="trace"/>
    <logger name="reactor.netty" level="debug"/>
  </springProfile>
</configuration>
```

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

## How to run (for development)

본 모듈 자체는 실행할 수 없다. 개발/확인 용도로 `test` 소스에 샘플 애플리케이션(`com.mycompany.Application`)이 포함되어 있으며,
이는 배포되는 jar 에 포함되지 않는다.

아래와 같이 실행한 후 [Swagger UI](http://localhost:8080/swagger-ui.html) 를 열어서 확인한다.

```commandline
$ SERVICE_KEY='...==' ./mvnw spring-boot:test-run
```

---

## Sample application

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
