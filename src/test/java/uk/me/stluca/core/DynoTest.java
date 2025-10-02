package uk.me.stluca.core;

import uk.me.stluca.bytes.OrderedBytesDyno;
import uk.me.stluca.core.util.DynoConvertible;
import uk.me.stluca.core.util.Mapper;
import uk.me.stluca.mappers.bytes.BytesMapper;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public abstract class DynoTest {

    protected abstract Dyno empty();

    @Nested
    class Contains {

        @Test
        void emptyDyno() {
            String json = "{}";
            Dyno dyno = empty();
            dyno.fromJson(json);
            assertThat(dyno.contains("mikuFans")).isFalse();
        }

        @Test
        void longEntry() {
            String json = """
                {"mikuFans":123}
                """;
            Dyno dyno = empty();
            dyno.fromJson(json);
            assertThat(dyno.contains("mikuFans")).isTrue();
        }

        @Test
        void booleanEntry() {
            String json = """
                {"mikuFan":true,"mikuHater":false}
                """;
            Dyno dyno = empty();
            dyno.fromJson(json);
            assertThat(dyno.contains("mikuFan")).isTrue();
            assertThat(dyno.contains("mikuHater")).isTrue();
        }

        @Test
        void stringEntry() {
            String json = """
                {"waifu":"miku"}
                """;
            Dyno dyno = empty();
            dyno.fromJson(json);
            assertThat(dyno.contains("waifu")).isTrue();
        }

        @Test
        void emptyObjectEntry() {
            String json = """
                {"waifu":{}}
                """;
            Dyno dyno = empty();
            dyno.fromJson(json);
            assertThat(dyno.contains("waifu")).isTrue();
        }

        @Test
        void emptyArrayEntry() {
            String json = """
                {"waifu":[]}
                """;
            Dyno dyno = empty();
            dyno.fromJson(json);
            assertThat(dyno.contains("waifu")).isTrue();
        }

        @Test
        void nullEntry() {
            String json = """
                {"mikuFlaws":null}
                """;
            Dyno dyno = empty();
            dyno.fromJson(json);
            assertThat(dyno.contains("mikuFlaws")).isTrue();
        }

        @Test
        void allEntryTypes() {
            String json = """
                {
                    "mikuFans": 123,
                    "mikuFan": true,
                    "waifu": "miku",
                    "object": {},
                    "array": []
                }
                """;
            Dyno dyno = empty();
            dyno.fromJson(json);
            assertThat(dyno.contains("mikuFans")).isTrue();
            assertThat(dyno.contains("mikuFan")).isTrue();
            assertThat(dyno.contains("waifu")).isTrue();
            assertThat(dyno.contains("object")).isTrue();
            assertThat(dyno.contains("array")).isTrue();
        }

        @Test
        void innerObjectEntry() {
            String json = """
                {
                    "me": {
                        "mikuFan": true,
                        "mikuFanSince": 120
                    }
                }
                """;
            Dyno dyno = empty();
            dyno.fromJson(json);
            assertThat(dyno.containsIncludingChildren( "mikuFan")).isTrue();
            assertThat(dyno.containsIncludingChildren( "mikuFanSince")).isTrue();
        }

        @Test
        void innerArrayElements() {
            String json = """
                {
                    "me": [
                        true,
                        120
                    ]
                }
                """;
            Dyno dyno = empty();
            dyno.fromJson(json);
            assertThat(dyno.contains("me")).isTrue();
        }

    }

    @Nested
    class Printing {

        @Test
        void stringEntry() {
            String json = """
                    {
                      "mikuFans": 123,
                      "mikuFan": true,
                      "waifu": "miku",
                      "nullable": null,
                      "object": {
                        "test": "value"
                      },
                      "array": [
                        true,
                        false,
                        null,
                        {},
                        [
                          123
                        ]
                      ]
                    }""";
            Dyno dyno = empty();
            dyno.fromJson(json);
            assertThat(dyno.toJson()).isEqualTo(json);
        }

    }

    @Nested
    class Building {

        @Test
        void usingWritePointer() {
            Dyno dyno = empty();
            WritePointer writer = dyno.writePointer();
            writer.valueObject()
                    .entry("waifu", "miku")
                    .entry("mikuFanNo", 123)
                    .entry("mikuFan", true)
                    .entry("mikuFlaws")
                    .entryObject("empty")
                    .entry("isNotEmpty", true)
                    .closeObject()
                    .entryArray("array")
                    .value(false)
                    .value(100)
                    .value("test")
                    .value()
                    .valueObject()
                    .entry("testing", "hello")
                    .closeObject()
                    .valueArray()
                    .value()
                    .closeArray()
                    .closeArray()
                    .closeObject()
                    .commit();
            String expectedJson = """
                    {
                      "waifu": "miku",
                      "mikuFanNo": 123,
                      "mikuFan": true,
                      "mikuFlaws": null,
                      "empty": {
                        "isNotEmpty": true
                      },
                      "array": [
                        false,
                        100,
                        "test",
                        null,
                        {
                          "testing": "hello"
                        },
                        [
                          null
                        ]
                      ]
                    }""";
            assertThat(dyno.toJson()).isEqualTo(expectedJson);
        }

    }

    @Nested
    class Converting {

        static class ToBuild implements DynoConvertible {

            long age;
            boolean isOld;
            String name;
            String importantField;
            Converting.NestedClass nested;

        }

        static class NestedClass {

            long whatever;

        }

        Dyno dyno = empty();
        WritePointer writer = dyno.writePointer();

        @Test
        void convertUsingWriter() {
            writer.valueObject()
                    .entry("age", 45)
                    .entry("isOld", true)
                    .entry("name", "Bruce")
                    .entry("importantField")
                    .entryObject("nested")
                    .entry("whatever", 100)
                    .closeObject()
                    .closeObject()
                    .commit();
            Converting.ToBuild toBuild = new Converting.ToBuild();
            toBuild.convertFrom(dyno);
            assertThat(toBuild.age).isEqualTo(45);
            assertThat(toBuild.isOld).isTrue();
            assertThat(toBuild.name).isEqualTo("Bruce");
            assertThat(toBuild.importantField).isNull();
            // assertThat(toBuild.nested.whatever).isNull();
        }

    }

    @Nested
    class Mapping {

        @Test
        void canMap() {
            Dyno dyno = empty();
            WritePointer writer = dyno.writePointer();
            writer.valueObject()
                    .entry("age", 123)
                    .entryObject("name")
                    .entry("first", "bruce")
                    .entry("last", "brucey")
                    .closeObject()
                    .closeObject()
                    .commit();
            ReadPointer in = dyno.readPointer();
            OrderedBytesDyno mapped = OrderedBytesDyno.empty();
            WritePointer out = mapped.writePointer();
            Mapper mapper = BytesMapper.from(".name .first");
            mapper.map(in, out);
            assertThat(mapped.string()).isEqualTo("bruce");
        }

    }

    @Nested
    class Writing {

        @Test
        void writeToExisting() {
            Dyno dyno = empty();
            WritePointer writer = dyno.writePointer();
            writer.valueObject()
                    .entry("test", 123)
                    .closeObject()
                    .commit();
            writer = dyno.writePointer();
            writer.entry("newtest", 321)
                    .commit();
            assertThat(dyno.contains("test")).isTrue();
            assertThat(dyno.contains("newtest")).isTrue();
        }

    }

}